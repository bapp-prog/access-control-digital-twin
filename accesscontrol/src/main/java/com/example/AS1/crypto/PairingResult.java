package com.example.AS1.crypto;

import java.math.BigInteger; /**
 * 双线性对结果接口
 */
public interface PairingResult {
    /**
     * 对结果进行指数运算
     * @param exponent 指数
     * @return 运算结果
     */
    PairingResult pow(BigInteger exponent);

    /**
     * 与另一个结果相乘
     * @param other 另一个双线性对结果
     * @return 相乘结果
     */
    PairingResult multiply(PairingResult other);

    /**
     * 计算逆元
     * @return 逆元结果
     */
    PairingResult inverse();
}
