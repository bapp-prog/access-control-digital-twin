package com.example.AS1.crypto;

import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.math.ec.ECPoint;

import java.math.BigInteger; /**
 * Tate对结果实现
 */
public class TatePairingResult implements PairingResult {
    private final ECPoint a;
    private final ECPoint b;
    private final ECDomainParameters G;
    private final ECDomainParameters GT;
    private BigInteger exponent = BigInteger.ONE;

    public TatePairingResult(ECPoint a, ECPoint b, ECDomainParameters G, ECDomainParameters GT) {
        this.a = a;
        this.b = b;
        this.G = G;
        this.GT = GT;
    }

    private TatePairingResult(ECPoint a, ECPoint b, BigInteger exponent,
                              ECDomainParameters G, ECDomainParameters GT) {
        this.a = a;
        this.b = b;
        this.exponent = exponent;
        this.G = G;
        this.GT = GT;
    }

    @Override
    public PairingResult pow(BigInteger exponent) {
        return new TatePairingResult(a, b, this.exponent.multiply(exponent).mod(G.getN()), G, GT);
    }

    @Override
    public PairingResult multiply(PairingResult other) {
        if (!(other instanceof TatePairingResult)) {
            throw new IllegalArgumentException("不支持的配对结果类型");
        }

        TatePairingResult otherResult = (TatePairingResult) other;
        // 实现配对结果的乘法
        // 这里是简化实现
        return new TatePairingResult(a, b, this.exponent.add(otherResult.exponent).mod(G.getN()), G, GT);
    }

    @Override
    public PairingResult inverse() {
        return new TatePairingResult(a, b, exponent.negate().mod(G.getN()), G, GT);
    }
}
