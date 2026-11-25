package AdventOfCodeKotlin.puzzles.EverybodyCodes2026

import AdventOfCodeKotlin.framework.Example
import AdventOfCodeKotlin.framework.everybodycodes.EverybodyCodesPuzzle
import AdventOfCodeKotlin.framework.getAsString
import kotlin.collections.toSet

private class Quest06 : EverybodyCodesPuzzle(2026, 6) {
    init {
//        funcPart1 = ::part1
        funcPart2 = ::part2
        funcPart3 = ::part3
    }

    fun parseInput(input: String): Map<String, List<String>> {
        return input.getAsString().associate { line ->
            val (key, value) = line.split(":")
            key to value.split(",")
        }
    }

    fun part1(input: String): String {
        val chains = parseInput(input)
        var ingredientsToCheck = chains["NULL"]!!.toSet()
        val ingredientsUsed = mutableSetOf<String>()
        ingredientsUsed.addAll(ingredientsToCheck)
        while (true) {
            val newIngredientsToCheck = ingredientsToCheck.flatMap {
                chains[it] ?: emptyList()
            }
                .filter { it != "NULL" && it !in ingredientsUsed }
                .toSet()
            if (newIngredientsToCheck.isNotEmpty()) {
                ingredientsUsed.addAll(newIngredientsToCheck)
                ingredientsToCheck = newIngredientsToCheck
            } else {
                break
            }
        }

        return ingredientsUsed.size.toString()
    }

    fun part2(input: String): String {
        val chains = parseInput(input)
        val productsWithNull = findProductsContaining(chains, "NULL")

        return productsWithNull.size.toString()
    }

    private fun findProductsContaining(chains: Map<String, List<String>>, string: String): MutableSet<String> {
        var ingredientsToCheck = setOf(string)
        val productsWithNull = mutableSetOf<String>()
        while (true) {
            val newIngredientsToCheck = ingredientsToCheck.flatMap {
                chains.filter { entry -> entry.value.contains(it) }.keys
            }
                .filter { it != string && it !in productsWithNull }
                .toSet()
            if (newIngredientsToCheck.isNotEmpty()) {
                productsWithNull.addAll(newIngredientsToCheck)
                ingredientsToCheck = newIngredientsToCheck
            } else {
                break
            }
        }
        return productsWithNull
    }

    fun part3(input: String): String {
        val chains = parseInput(input)
        return listOf(findProductsContaining(chains, "NULLv1"),
            findProductsContaining(chains, "NULLv2"),
            findProductsContaining(chains, "NULLv3")).flatten()
            .groupingBy { it }
            .eachCount()
            .filter { it.value > 1 }
            .count()
            .toString()

    }
}


fun main() {
    val puzzle = Quest06()

    puzzle.addExample(
        1, Example(
            "7",
            """
            BRDS:FLWR,SLTT,YSTS
            FLWR:SLTT,YSTS
            SLTT:YSTS,MLKK,BTTR
            NULL:BRDS,FLWR,SLTT
            YSTS:BRDS,FLWR
            MLKK:SPCS,NULL
            HNYN:BRDS,FLWR,SLTT,YSTS
        """.trimIndent()
        )
    )


    puzzle.addExample(
        1, Example(
            "49", """
            SBGR:RYXJ
            NPJW:FRYX,ZYXW,NGVX,SFTF
            NPBH:BXBF,SZRL
            RYBR:YPGZ,SLVH
            TPLV:BMHG,XLBB,SZBG,JJPL
            RBJN:FNPB
            YBPR:VMRV
            BYXH:RGVJ
            PVSZ:RVGR,TVBR
            MHBN:JJPL
            BTNF:NNFN
            ZVZF:JFLT
            YFZW:ZXWN,NGVX,RGMH
            NTVB:ZRTT,VSHM,WGLM
            XWJH:BHWS
            YZRF:ZJFS,NNFN
            RBPH:YLHM,BTRR
            XLBB:MMBZ,MPSL,MHTZ
            RNJH:LPTL
            PNYG:NPJW,JFLT
            WGLM:TNWX
            RGVJ:YRTM
            TNWX:YRTM
            JFLT:BXBR,ZRTT
            BTRR:LXMJ,LZGW,GYZS,BYXH
            FNJY:BTNF,LPTL
            GSSZ:TFSB
            TTGL:BMHG
            HPHB:HHJG,WGTG
            RGMH:MLPY
            RYXJ:XFVH,JJPL
            MHTZ:BTNF
            SZBG:YBPR
            VSHM:BXBR,TTGL,ZRTT
            VMMF:FRYX,XJFF
            ZNBN:YRTM,HFLR
            MPSL:JJPL
            RWHZ:MHTZ,TTGL
            LPTL:XMMT
            ZXWN:BTRR,VMMF
            BMHG:NPJW,XMMT
            XFVH:XZNF
            GYZS:PVSZ
            LZGW:SFTF
            BHWS:BYXH
            NGVX:PJHX
            FMHV:NGVX,SZRL
            MLPY:FNJY,RGMH
            SMFT:MPSL
            XMMT:FPZJ,SLVH
            YRYS:ZNBN
            YLHM:VSHM,XFVH
            XZNF:HHJG
            YRTM:LXMJ
            NULL:BTRR,TPLV,NPJW,VSHM,YFZW
            VPJJ:VMRV
            JBWV:NGVX
            BXBF:RGMX
            PJHX:HPHB,BTNF
            RVGR:ZYXW,PNYG
            SFTF:WRZT
            SZRL:FNJY
            TFSB:ZVZF
        """.trimIndent()
        )
    )
    puzzle.execute()
}
