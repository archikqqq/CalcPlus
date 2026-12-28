package io.github.calcplus.domain

import org.junit.Assert.*
import org.junit.Test

class CalculatorTest {
    private fun calc(expr: String) = MathEvaluator.evaluate(expr).getOrThrow()

    @Test fun precedence() {
        assertEquals("-4", calc("−2^2"))
        assertEquals("4", calc("(−2)^2"))
        assertEquals("0.25", calc("2^−2"))
        assertEquals("512", calc("2^3^2"))
        assertEquals("-6", calc("−3!"))
        assertEquals("14", calc("2(3+4)"))
        assertEquals("4575", calc("(128,75+346,25)×(18−4)÷2+1250"))
    }

    @Test fun tinyNumbers() {
        assertEquals("0.0000000000001", calc("10^−13"))
        assertEquals("10000000000000000", calc("1÷10^−16"))
        assertEquals("0.3", calc("0,1+0,2"))
    }

    @Test fun recallPreservesExponentAndSign() {
        for (n in listOf(1e-13, -1e-8, 1e20, -42.0)) {
            val recalled = MathEvaluator.formatResult(n)
            assertEquals(n, calc(recalled).toDouble(), 0.0)
        }
    }

    @Test fun functions() {
        assertEquals("0.5", calc("sin(30)"))
        assertEquals("0", calc("cos(90)"))
        assertEquals("1", MathEvaluator.evaluate("sin(π÷2)", false).getOrThrow())
        assertEquals("9", calc("√(81)"))
        assertEquals("5", calc("50%×10"))
        assertEquals("10", MathEvaluator.evaluate("Ans×2", ansValue = "5").getOrThrow())
    }

    @Test fun invalidInput() {
        for (expr in listOf("1÷0","√(−1)","tan(90)","171!","1,2,3","2)","sin(","1+".repeat(5000))) {
            assertTrue(expr.take(20), MathEvaluator.evaluate(expr).isFailure)
        }
    }

    @Test fun signedFractions() {
        fun f(n: String, d: String) = FractionNumber.fromMixed("", n, d).getOrThrow()
        assertEquals("-1/2", f("1","-2").toImproperString())
        assertEquals("1/2", f("-1","-2").toImproperString())
        assertEquals("-1/6", (f("1","-2")+f("1","3")).toImproperString())
        assertEquals("-3/2", FractionNumber.fromMixed("-1","1","2").getOrThrow().toImproperString())
        assertEquals("3/8", FractionNumber.fromDecimal("0,375").getOrThrow().toImproperString())
        assertTrue(FractionNumber.fromMixed("","1","0").isFailure)
        assertTrue(FractionNumber.fromDecimal("1e-99999999").isFailure)
    }

    @Test fun conversion() {
        for (category in ConverterCategory.entries) {
            val units = UnitConverter.getUnits(category)
            for (to in units) {
                val value = UnitConverter.convert("12,5", category, units[0], to)
                assertEquals(12.5, UnitConverter.convert(value, category, to, units[0]).toDouble(), 0.000001)
            }
        }
        val (c,f) = UnitConverter.getUnits(ConverterCategory.TEMPERATURE)
        assertEquals("212", UnitConverter.convert("100", ConverterCategory.TEMPERATURE, c, f))
    }
}
