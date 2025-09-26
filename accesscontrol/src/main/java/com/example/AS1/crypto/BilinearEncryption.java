package com.example.AS1.crypto;

import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.math.ec.ECPoint;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import java.security.*;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

// 初始化加密提供者

/**
 * 双线性加密算法实现类
 */
public class BilinearEncryption {
    // 安全参数
    private final int lambda;

    // 群参数
    private BigInteger p, q, r, N;
    private ECDomainParameters Gp, Gq, Gr, GT;
    private BilinearPairing e; // 双线性映射

    // 生成器
    private ECPoint gp, gr;

    /**
     * 构造函数，初始化安全参数
     * @param lambda 安全参数
     */
    public BilinearEncryption(int lambda) {
        this.lambda = lambda;
    }

    /**
     * 群生成器，生成各类群参数
     */
    public void generateGroups() {
        // 生成大素数 p, q, r
        p = generatePrime(lambda);
        q = generatePrime(lambda);
        r = generatePrime(lambda);
        N = p.multiply(q).multiply(r);

        // 初始化椭圆曲线群，实际实现中需要选择合适的曲线参数
        Gp = createECGroup(p);
        Gq = createECGroup(q);
        Gr = createECGroup(r);
        GT = createTargetGroup();

        // 初始化双线性映射
        e = createBilinearPairing(Gp, GT);

        // 选择生成元
        gp = Gp.getG(); // Gp的生成元
        gr = Gr.getG(); // Gr的生成元
    }

    /**
     * Setup算法，生成主公私钥对
     * @return 包含mpk和msk的映射
     */
    public Map<String, Object> setup() {
        // 随机选择参数
        BigInteger a = new BigInteger(N.bitLength(), new SecureRandom());
        BigInteger omega = new BigInteger(N.bitLength(), new SecureRandom());

        // 随机选择R0, R1 ∈ Gr
        ECPoint R0 = randomPoint(Gr);
        ECPoint R1 = randomPoint(Gr);

        // 计算公钥组件
        ECPoint A0 = gp.add(R0); // A0 = g_p · R0
        ECPoint A1 = gp.multiply(a).add(R1); // A1 = g_p^a · R1

        // 计算Y = e(g_p, g_p)^ω
        PairingResult egpGp = e.pair(gp, gp);
        PairingResult Y = egpGp.pow(omega);

        // 组装公钥和私钥
        Map<String, Object> mpk = new HashMap<>();
        mpk.put("A0", A0);
        mpk.put("A1", A1);
        mpk.put("gr", gr);
        mpk.put("Y", Y);

        Map<String, Object> msk = new HashMap<>();
        msk.put("gp", gp);
        msk.put("a", a);
        msk.put("omega", omega);

        Map<String, Object> result = new HashMap<>();
        result.put("mpk", mpk);
        result.put("msk", msk);

        return result;
    }

    /**
     * 密钥生成算法
     * @param mpk 主公钥
     * @param msk 主私钥
     * @param n 属性数量
     * @return 解密密钥
     */
    public Map<String, Object> keyGen(Map<String, Object> mpk, Map<String, Object> msk, int n) {
        SecureRandom random = new SecureRandom();
        BigInteger[] t = new BigInteger[n];
        BigInteger sumT = BigInteger.ZERO;

        // 生成随机数t_i并计算总和
        for (int i = 0; i < n; i++) {
            t[i] = new BigInteger(N.bitLength(), random);
            sumT = sumT.add(t[i]).mod(N);
        }

        ECPoint gp = (ECPoint) msk.get("gp");
        BigInteger omega = (BigInteger) msk.get("omega");
        BigInteger a = (BigInteger) msk.get("a");

        // 计算D0 = g_p^(ω - t)
        ECPoint D0 = gp.multiply(omega.subtract(sumT).mod(N));

        // 计算D_i = g_p^(t_i / a)，这里使用a的逆元
        BigInteger aInv = a.modInverse(N);
        Map<Integer, ECPoint> DiMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            BigInteger exponent = t[i].multiply(aInv).mod(N);
            DiMap.put(i + 1, gp.multiply(exponent));
        }

        // 组装解密密钥
        Map<String, Object> sk = new HashMap<>();
        sk.put("D0", D0);
        sk.put("Di", DiMap);

        return sk;
    }

    /**
     * 解密算法
     * @param mpk 主公钥
     * @param ct 密文
     * @param S 属性集合
     * @param sk 解密密钥
     * @return 解密后的消息
     */
    public byte[] decrypt(Map<String, Object> mpk, Map<String, Object> ct,
                          Map<Integer, Integer> S, Map<String, Object> sk) {
        // 获取密文组件
        byte[] Ctilde = (byte[]) ct.get("Ctilde");
        ECPoint C0 = (ECPoint) ct.get("C0");
        Map<String, ECPoint> Cij = (Map<String, ECPoint>) ct.get("Cij");

        // 获取私钥组件
        ECPoint D0 = (ECPoint) sk.get("D0");
        Map<Integer, ECPoint> DiMap = (Map<Integer, ECPoint>) sk.get("Di");

        // 计算e(C0, D0)
        PairingResult eC0D0 = e.pair(C0, D0);

        // 计算乘积项
        PairingResult product = eC0D0;
        for (Map.Entry<Integer, Integer> entry : S.entrySet()) {
            int i = entry.getKey();
            int j = entry.getValue();
            ECPoint CijPoint = Cij.get(i + "," + j);
            ECPoint Di = DiMap.get(i);

            PairingResult eCijDi = e.pair(CijPoint, Di);
            product = product.multiply(eCijDi);
        }

        // 执行最终解密计算
        // 注意：实际实现中需要处理消息与双线性对结果的结合
        // 这里简化了实现，实际应用需要更复杂的处理

        return decryptMessage(Ctilde, product);
    }

    // 辅助方法：生成大素数
    private BigInteger generatePrime(int bitLength) {
        return new BigInteger(bitLength, 100, new SecureRandom());
    }

    // 辅助方法：创建椭圆曲线群
    private ECDomainParameters createECGroup(BigInteger order) {
        // 实际实现中需要选择合适的椭圆曲线参数
        // 这里仅为示例，实际使用中应选择标准曲线
        return ECCurveUtil.createSecp256k1Parameters();
    }

    // 辅助方法：创建目标群
    private ECDomainParameters createTargetGroup() {
        // 实现目标群GT的创建
        return createECGroup(N);
    }

    // 辅助方法：创建双线性映射
    private BilinearPairing createBilinearPairing(ECDomainParameters G, ECDomainParameters GT) {
        // 实现双线性映射
        return new TatePairing(G, GT);
    }

    // 辅助方法：在群中随机选择一个点
    private ECPoint randomPoint(ECDomainParameters group) {
        BigInteger r = group.getN();
        BigInteger k = new BigInteger(r.bitLength(), new SecureRandom());
        return group.getG().multiply(k).normalize();
    }

    // 辅助方法：解密消息
    private byte[] decryptMessage(byte[] cTilde, PairingResult pairing) {
        // 实现消息解密的具体逻辑
        // 这部分需要根据实际的加密方式实现
        return cTilde; // 简化实现
    }
}
