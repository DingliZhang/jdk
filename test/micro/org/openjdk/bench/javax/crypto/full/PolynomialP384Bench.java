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

package org.openjdk.bench.javax.crypto.full;

import java.math.BigInteger;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import sun.security.util.math.ImmutableIntegerModuloP;
import sun.security.util.math.IntegerFieldModuloP;
import sun.security.util.math.MutableIntegerModuloP;
import sun.security.util.math.intpoly.IntegerPolynomialP384;

@Fork(value = 2, jvmArgsAppend = {
    "--add-exports=java.base/sun.security.util.math=ALL-UNNAMED",
    "--add-exports=java.base/sun.security.util.math.intpoly=ALL-UNNAMED"})
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Thread)
public class PolynomialP384Bench {
    private MutableIntegerModuloP value;
    private ImmutableIntegerModuloP factor;

    @Setup
    public void setup() {
        IntegerFieldModuloP field = IntegerPolynomialP384.ONE;
        // The affine coordinates of the P-384 base point.
        value = field.getElement(new BigInteger("aa87ca22be8b05378eb1c71ef320ad746e1d3b628ba79b98"
                + "59f741e082542a385502f25dbf55296c3a545e3872760ab7", 16)).mutable();
        factor = field.getElement(new BigInteger("3617de4a96262c6f5d9e98bf9292dc29f8f41dbd289a147c"
                + "e9da3113b5f0b8c00a60b1ce1d7e819d7a431d7c90ea0e5f", 16));
    }

    @Benchmark
    public MutableIntegerModuloP multiply() {
        return value.setProduct(factor);
    }

    @Benchmark
    public MutableIntegerModuloP square() {
        return value.setSquare();
    }
}
