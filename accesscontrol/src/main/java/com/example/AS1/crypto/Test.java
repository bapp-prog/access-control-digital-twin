package com.example.AS1.crypto;

import java.util.HashMap;
import java.util.Map;

public class Test {
    public void test(){
        int lambda = 256;
        BilinearEncryption encryption = new BilinearEncryption(lambda);

        // 2. 生成群参数
        encryption.generateGroups();
        System.out.println("群参数生成完成");

        // 3. 运行Setup算法，生成主公私钥
        Map<String, Object> setupResult = encryption.setup();
        Map<String, Object> mpk = (Map<String, Object>) setupResult.get("mpk");
        Map<String, Object> msk = (Map<String, Object>) setupResult.get("msk");
        System.out.println("Setup完成，生成主公私钥");

        // 4. 生成解密密钥，假设有3个属性
        int n = 3;
        Map<String, Object> sk = encryption.keyGen(mpk, msk, n);
        System.out.println("密钥生成完成");

        // 5. 准备密文和属性集合（这里省略加密过程，直接准备解密所需数据）
        // 实际应用中需要实现加密算法
        Map<String, Object> ct = new HashMap<>();
        // ... 填充密文数据

        // 6. 准备属性集合S
        Map<Integer, Integer> S = new HashMap<>();
        S.put(1, 1);  // 属性1选择第1个选项
        S.put(2, 2);  // 属性2选择第2个选项
        S.put(3, 1);  // 属性3选择第1个选项

        // 7. 执行解密
        byte[] message = encryption.decrypt(mpk, ct, S, sk);
        System.out.println("解密完成，消息长度: " + message.length);
    }
}
