package com.example.AS1.crypto;

import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.math.ec.ECPoint;

import java.math.BigInteger;

/**
 * 双线性映射接口
 */
public interface BilinearPairing {
    /**
     * 计算双线性对 e(a, b)
     * @param a 群G1中的元素
     * @param b 群G2中的元素
     * @return 双线性对结果，属于群GT
     */
    PairingResult pair(ECPoint a, ECPoint b);
}

