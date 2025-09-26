package com.example.AS1.crypto;


import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.math.ec.ECCurve;
import org.bouncycastle.math.ec.ECFieldElement;
import org.bouncycastle.math.ec.ECPoint;
import org.bouncycastle.math.ec.FixedPointCombMultiplier;

import java.math.BigInteger;

/**
 * 椭圆曲线工具类
 */
public class ECCurveUtil {
    /**
     * 创建secp256k1曲线参数
     * @return 椭圆曲线域参数
     */
    public static ECDomainParameters createSecp256k1Parameters() {
        // secp256k1曲线参数
        BigInteger p = new BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFEFFFFFC2F", 16);
        BigInteger a = BigInteger.ZERO;
        BigInteger b = new BigInteger("7", 16);
        BigInteger n = new BigInteger("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFEBAAEDCE6AF48A03BBFD25E8CD0364141", 16);
        BigInteger h = BigInteger.ONE;

        ECCurve.Fp curve = new ECCurve.Fp(p, a, b);
        ECPoint g = curve.createPoint(
                new BigInteger("79BE667EF9DCBBAC55A06295CE870B07029BFCDB2DCE28D959F2815B16F81798", 16),
                new BigInteger("483ADA7726A3C4655DA4FBFC0E1108A8FD17B448A68554199C47D08FFB10D4B8", 16)
        );

        return new ECDomainParameters(curve, g, n, h);
    }

    /**
     * 计算点的标量乘法，使用固定点组合乘法器提高效率
     * @param point 椭圆曲线上的点
     * @param scalar 标量
     * @return 乘法结果
     */
    public static ECPoint multiply(ECPoint point, BigInteger scalar) {
        return new FixedPointCombMultiplier().multiply(point, scalar).normalize();
    }

    /**
     * 检查点是否在曲线上
     * @param curve 椭圆曲线
     * @param point 要检查的点
     * @return 如果点在曲线上则返回true，否则返回false
     */
    public static boolean isPointOnCurve(ECCurve curve, ECPoint point) {
        if (point.isInfinity()) {
            return true;
        }

        ECFieldElement x = point.getXCoord();
        ECFieldElement y = point.getYCoord();

        // 检查是否满足椭圆曲线方程: y² = x³ + a*x + b
        ECFieldElement xCube = x.multiply(x).multiply(x);
        ECFieldElement ax = curve.getA().multiply(x);
        ECFieldElement rhs = xCube.add(ax).add(curve.getB());  // x³ + a*x + b

        return ax.equals(rhs);
    }
}
