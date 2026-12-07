/*
 * Copyright (c) 2026, Institute of Software, Chinese Academy of Sciences.
 * All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */


/*
 * @test
 * @bug 8399216
 * @summary Check P-384 products and squares, including in-place operations on signed limbs
 * @requires vm.compiler2.enabled
 * @modules java.base/sun.security.util.math java.base/sun.security.util.math.intpoly
 * @run main/othervm -Xbatch -XX:-TieredCompilation -XX:CompileThreshold=100 P384FieldOperations
 * @run main/othervm -Xbatch -XX:-TieredCompilation -XX:CompileThreshold=100
 *      -XX:+UnlockDiagnosticVMOptions -XX:-UseIntPolyP384Intrinsics P384FieldOperations
 */

import java.math.BigInteger;
import java.util.Random;
import sun.security.util.math.IntegerFieldModuloP;
import sun.security.util.math.IntegerModuloP;
import sun.security.util.math.intpoly.IntegerPolynomialP384;

public class P384FieldOperations {
    private static final IntegerFieldModuloP FIELD = IntegerPolynomialP384.ONE;
    private static final BigInteger P = IntegerPolynomialP384.MODULUS;

    private static void check(IntegerModuloP actual, BigInteger expected) {
        BigInteger value = actual.asBigInteger();
        if (!value.equals(expected.mod(P))) {
            throw new AssertionError("Expected " + expected.mod(P) + ", got " + value);
        }
    }

    private static void checkPair(BigInteger a, BigInteger b) {
        var x = FIELD.getElement(a);
        var y = FIELD.getElement(b);
        var difference = x.mutable().setDifference(y);
        var sum = x.mutable().setSum(y);
        var d = a.subtract(b);
        var s = a.add(b);
        check(difference.multiply(sum), d.multiply(s));
        check(difference.mutable().setProduct(sum), d.multiply(s));
        check(sum.mutable().setSquare(), s.multiply(s));
        // P-384 accepts two additions before a multiplication needs reduction.
        var twiceSum = sum.mutable().setSum(sum);
        var twiceDifference = difference.mutable().setSum(difference);
        check(twiceSum.multiply(twiceDifference), s.multiply(d).shiftLeft(2));
        check(twiceDifference.setSquare(), d.multiply(d).shiftLeft(2));
        var alias = difference.mutable();
        check(alias.setProduct(alias), d.multiply(d));
        check(difference.setSquare(), d.multiply(d));
    }

    public static void main(String[] args) {
        BigInteger[] edges = {
            BigInteger.ZERO, BigInteger.ONE, BigInteger.ONE.shiftLeft(54),
            BigInteger.ONE.shiftLeft(55).subtract(BigInteger.ONE), BigInteger.ONE.shiftLeft(55),
            BigInteger.ONE.shiftLeft(383), P.subtract(BigInteger.TWO), P.subtract(BigInteger.ONE)
        };
        for (var a : edges) {
            for (var b : edges) {
                checkPair(a, b);
            }
        }
        var random = new Random(384);
        for (int i = 0; i < 1000; i++) {
            checkPair(new BigInteger(384, random), new BigInteger(384, random));
        }
    }
}
