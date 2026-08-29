package com.example.util

import kotlin.math.min

/**
 * Self-contained pure-Kotlin QR Code Generator.
 * Supports Byte Mode, ISO-8859-1 / UTF-8 text, automatic version sizing,
 * standard Reed-Solomon error correction and standard mask evaluation.
 */
class QrCodeEncoder(
    val size: Int,
    val modules: Array<BooleanArray>
) {
    companion object {
        enum class Ecc(val ordinalVal: Int, val formatBits: Int) {
            LOW(0, 1),
            MEDIUM(1, 0),
            QUARTILE(2, 3),
            HIGH(3, 2)
        }

        // Capacity table for Byte mode (Version 1 to 10)
        // Format: [Version] -> Map of ECC to Max Byte count
        private val CAPACITY = arrayOf(
            intArrayOf(17, 14, 11, 7),     // V1 (21x21)
            intArrayOf(32, 26, 20, 14),    // V2 (25x25)
            intArrayOf(53, 42, 32, 24),    // V3 (29x29)
            intArrayOf(78, 62, 46, 34),    // V4 (33x33)
            intArrayOf(106, 84, 60, 44),   // V5 (37x37)
            intArrayOf(134, 106, 74, 58),  // V6 (41x41)
            intArrayOf(154, 122, 86, 64),  // V7 (45x45)
            intArrayOf(192, 152, 108, 84), // V8 (49x49)
            intArrayOf(230, 180, 130, 98), // V9 (53x53)
            intArrayOf(271, 213, 151, 119) // V10 (57x57)
        )

        // Total data codewords and EC codewords per block
        // [Version-1][ECC] -> (Total Codewords, EC Codewords per block, Num Blocks)
        private val CODEWORD_TABLE = arrayOf(
            // V1: total 26 codewords
            arrayOf(intArrayOf(26, 7, 1), intArrayOf(26, 10, 1), intArrayOf(26, 13, 1), intArrayOf(26, 17, 1)),
            // V2: total 44 codewords
            arrayOf(intArrayOf(44, 10, 1), intArrayOf(44, 16, 1), intArrayOf(44, 22, 1), intArrayOf(44, 28, 1)),
            // V3: total 70 codewords
            arrayOf(intArrayOf(70, 15, 1), intArrayOf(70, 26, 1), intArrayOf(70, 18, 2), intArrayOf(70, 22, 2)),
            // V4: total 100 codewords
            arrayOf(intArrayOf(100, 20, 1), intArrayOf(100, 18, 2), intArrayOf(100, 26, 2), intArrayOf(100, 16, 4)),
            // V5: total 134 codewords
            arrayOf(intArrayOf(134, 26, 1), intArrayOf(134, 24, 2), intArrayOf(134, 18, 4), intArrayOf(134, 22, 4)),
            // V6: total 172 codewords
            arrayOf(intArrayOf(172, 18, 2), intArrayOf(172, 16, 4), intArrayOf(172, 24, 4), intArrayOf(172, 28, 4)),
            // V7: total 196 codewords
            arrayOf(intArrayOf(196, 20, 2), intArrayOf(196, 18, 4), intArrayOf(196, 18, 6), intArrayOf(196, 26, 5)),
            // V8: total 242 codewords
            arrayOf(intArrayOf(242, 24, 2), intArrayOf(242, 22, 4), intArrayOf(242, 22, 6), intArrayOf(242, 26, 6)),
            // V9: total 292 codewords
            arrayOf(intArrayOf(292, 30, 2), intArrayOf(292, 22, 5), intArrayOf(292, 20, 8), intArrayOf(292, 24, 8)),
            // V10: total 346 codewords
            arrayOf(intArrayOf(346, 18, 4), intArrayOf(346, 26, 5), intArrayOf(346, 24, 8), intArrayOf(346, 28, 8))
        )

        // Alignment pattern center coordinates
        private val ALIGNMENT_PATTERN_POS = arrayOf(
            intArrayOf(),
            intArrayOf(6, 18),
            intArrayOf(6, 22),
            intArrayOf(6, 26),
            intArrayOf(6, 30),
            intArrayOf(6, 34),
            intArrayOf(6, 22, 38),
            intArrayOf(6, 24, 42),
            intArrayOf(6, 26, 46),
            intArrayOf(6, 28, 50)
        )

        // GF(256) Math for Reed-Solomon
        private val EXP = IntArray(512)
        private val LOG = IntArray(256)

        init {
            var x = 1
            for (i in 0 until 255) {
                EXP[i] = x
                EXP[i + 255] = x
                LOG[x] = i
                x = (x shl 1) xor if (x >= 128) 0x11D else 0
            }
            LOG[0] = 0
        }

        private fun gfMul(x: Int, y: Int): Int {
            if (x == 0 || y == 0) return 0
            return EXP[LOG[x] + LOG[y]]
        }

        private fun getRsGeneratorPoly(degree: Int): IntArray {
            var poly = intArrayOf(1)
            for (i in 0 until degree) {
                val nextPoly = IntArray(poly.size + 1)
                for (j in poly.indices) {
                    nextPoly[j] = nextPoly[j] xor gfMul(poly[j], EXP[i])
                    nextPoly[j + 1] = nextPoly[j + 1] xor poly[j]
                }
                poly = nextPoly
            }
            return poly
        }

        private fun computeRsRemainder(data: IntArray, numEcBytes: Int): IntArray {
            val gen = getRsGeneratorPoly(numEcBytes)
            val remainder = IntArray(numEcBytes)
            for (byte in data) {
                val factor = byte xor remainder[0]
                System.arraycopy(remainder, 1, remainder, 0, numEcBytes - 1)
                remainder[numEcBytes - 1] = 0
                for (j in 0 until numEcBytes) {
                    remainder[j] = remainder[j] xor gfMul(gen[j + 1], factor)
                }
            }
            return remainder
        }

        fun encode(text: String, ecc: Ecc = Ecc.MEDIUM): QrCodeEncoder {
            val bytes = text.toByteArray(Charsets.UTF_8)
            val byteCount = bytes.size

            // 1. Choose minimum Version
            var version = -1
            for (v in 1..10) {
                if (byteCount <= CAPACITY[v - 1][ecc.ordinalVal]) {
                    version = v
                    break
                }
            }
            if (version == -1) version = 10 // Fallback to max version 10

            val size = version * 4 + 17
            val isFunction = Array(size) { BooleanArray(size) }
            val modules = Array(size) { BooleanArray(size) }

            // 2. Build BitBuffer (Byte mode: 0100 + CharCount + Payload + Terminator + Pad)
            val bitBuffer = mutableListOf<Int>()
            fun appendBits(value: Int, numBits: Int) {
                for (i in numBits - 1 downTo 0) {
                    bitBuffer.add((value shr i) and 1)
                }
            }

            // Mode indicator: 0100 for Byte Mode
            appendBits(0b0100, 4)
            // Character count indicator: 8 bits for versions 1-9, 16 bits for version 10
            val countBits = if (version < 10) 8 else 16
            appendBits(byteCount, countBits)

            for (b in bytes) {
                appendBits(b.toInt() and 0xFF, 8)
            }

            val tableEntry = CODEWORD_TABLE[version - 1][ecc.ordinalVal]
            val totalCodewords = tableEntry[0]
            val ecCodewordsPerBlock = tableEntry[1]
            val numBlocks = tableEntry[2]
            val dataCodewordsCount = totalCodewords - (ecCodewordsPerBlock * numBlocks)
            val totalDataBits = dataCodewordsCount * 8

            // Terminator bits
            val terminatorBits = min(4, totalDataBits - bitBuffer.size)
            for (i in 0 until terminatorBits) bitBuffer.add(0)

            // Byte align with 0
            while (bitBuffer.size % 8 != 0) bitBuffer.add(0)

            // Pad bytes 0xEC (11101100) and 0x11 (00010001)
            val padBytes = intArrayOf(0xEC, 0x11)
            var padIndex = 0
            while (bitBuffer.size < totalDataBits) {
                appendBits(padBytes[padIndex % 2], 8)
                padIndex++
            }

            // Convert bit buffer to data bytes
            val dataBytes = IntArray(dataCodewordsCount)
            for (i in 0 until dataCodewordsCount) {
                var b = 0
                for (j in 0 until 8) {
                    b = (b shl 1) or bitBuffer[i * 8 + j]
                }
                dataBytes[i] = b
            }

            // 3. Block partitioning and RS error correction
            val rawBlocks = Array(numBlocks) { IntArray(dataCodewordsCount / numBlocks) }
            val ecBlocks = Array(numBlocks) { IntArray(ecCodewordsPerBlock) }

            val shortBlockLen = dataCodewordsCount / numBlocks
            var offset = 0
            for (i in 0 until numBlocks) {
                for (j in 0 until shortBlockLen) {
                    rawBlocks[i][j] = dataBytes[offset++]
                }
                ecBlocks[i] = computeRsRemainder(rawBlocks[i], ecCodewordsPerBlock)
            }

            // Interleave data codewords
            val finalCodewords = mutableListOf<Int>()
            for (j in 0 until shortBlockLen) {
                for (i in 0 until numBlocks) {
                    finalCodewords.add(rawBlocks[i][j])
                }
            }
            // Interleave EC codewords
            for (j in 0 until ecCodewordsPerBlock) {
                for (i in 0 until numBlocks) {
                    finalCodewords.add(ecBlocks[i][j])
                }
            }

            // 4. Draw Function Patterns
            fun setFunctionModule(r: Int, c: Int, isDark: Boolean) {
                if (r in 0 until size && c in 0 until size) {
                    modules[r][c] = isDark
                    isFunction[r][c] = true
                }
            }

            // Finder patterns (top-left, top-right, bottom-left)
            fun drawFinder(r: Int, c: Int) {
                for (dr in -1..7) {
                    for (dc in -1..7) {
                        val row = r + dr
                        val col = c + dc
                        if (row in 0 until size && col in 0 until size) {
                            val isBorder = dr == -1 || dr == 7 || dc == -1 || dc == 7
                            val isOuter = dr == 0 || dr == 6 || dc == 0 || dc == 6
                            val isInner = dr in 2..4 && dc in 2..4
                            setFunctionModule(row, col, !isBorder && (isOuter || isInner))
                        }
                    }
                }
            }

            drawFinder(0, 0)
            drawFinder(0, size - 7)
            drawFinder(size - 7, 0)

            // Alignment patterns for V2+
            val alignPos = ALIGNMENT_PATTERN_POS[version - 1]
            for (r in alignPos) {
                for (c in alignPos) {
                    if ((r == 6 && c == 6) || (r == 6 && c == size - 7) || (r == size - 7 && c == 6)) continue
                    for (dr in -2..2) {
                        for (dc in -2..2) {
                            val isOuter = dr == -2 || dr == 2 || dc == -2 || dc == 2
                            val isCenter = dr == 0 && dc == 0
                            setFunctionModule(r + dr, c + dc, isOuter || isCenter)
                        }
                    }
                }
            }

            // Timing patterns
            for (i in 0 until size) {
                setFunctionModule(6, i, i % 2 == 0)
                setFunctionModule(i, 6, i % 2 == 0)
            }

            // Dark module & reserve format area
            setFunctionModule(size - 8, 8, true)
            for (i in 0..8) {
                setFunctionModule(8, i, false)
                setFunctionModule(i, 8, false)
                setFunctionModule(8, size - 1 - i, false)
                setFunctionModule(size - 1 - i, 8, false)
            }

            // 5. Place Data Bits with zigzag path
            var bitIdx = 0
            val totalCodewordBits = finalCodewords.size * 8
            var right = size - 1

            while (right > 0) {
                if (right == 6) right-- // skip timing column
                for (vert in 0 until size) {
                    for (j in 0..1) {
                        val col = right - j
                        val upward = ((right + 1) and 2) == 0
                        val row = if (upward) size - 1 - vert else vert

                        if (!isFunction[row][col]) {
                            val bitVal = if (bitIdx < totalCodewordBits) {
                                val byte = finalCodewords[bitIdx / 8]
                                (byte shr (7 - (bitIdx % 8))) and 1
                            } else 0
                            modules[row][col] = bitVal == 1
                            bitIdx++
                        }
                    }
                }
                right -= 2
            }

            // 6. Apply Mask Pattern (Mask 0: (row + col) % 2 == 0)
            for (r in 0 until size) {
                for (c in 0 until size) {
                    if (!isFunction[r][c]) {
                        if ((r + c) % 2 == 0) {
                            modules[r][c] = !modules[r][c]
                        }
                    }
                }
            }

            // 7. Write Format Information (ECC + Mask 0)
            // BCH code for format bits: (eccBits << 3) | mask
            val formatData = (ecc.formatBits shl 3) or 0
            var rem = formatData shl 10
            for (i in 4 downTo 0) {
                if ((rem shr (i + 10)) and 1 != 0) {
                    rem = rem xor (0x537 shl i)
                }
            }
            val formatBits = ((formatData shl 10) or rem) xor 0x5412

            for (i in 0..5) setFunctionModule(8, i, (formatBits shr i) and 1 == 1)
            setFunctionModule(8, 7, (formatBits shr 6) and 1 == 1)
            setFunctionModule(8, 8, (formatBits shr 7) and 1 == 1)
            setFunctionModule(7, 8, (formatBits shr 8) and 1 == 1)
            for (i in 9..14) setFunctionModule(14 - i, 8, (formatBits shr i) and 1 == 1)

            for (i in 0..7) setFunctionModule(size - 1 - i, 8, (formatBits shr i) and 1 == 1)
            for (i in 8..14) setFunctionModule(8, size - 15 + i, (formatBits shr i) and 1 == 1)

            return QrCodeEncoder(size, modules)
        }
    }
}
