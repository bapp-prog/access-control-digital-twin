package com.example.AS1.service;

import com.sun.org.apache.xerces.internal.impl.dv.util.HexBin;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import sun.misc.BASE64Decoder;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;

public class Tools {

    public static boolean verfiySignature(String hash, String sign,String pk) throws Exception {
        PublicKey publicKeyGolbal=jiexiPK(pk);
        byte[] arr= HexBin.decode(sign);
        boolean bool=false;
        try{
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            Signature signature = Signature.getInstance("MD5withRSA");

            X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(publicKeyGolbal.getEncoded());
            keyFactory = KeyFactory.getInstance("RSA");
            PublicKey publicKey = keyFactory.generatePublic(x509EncodedKeySpec);
            signature = Signature.getInstance("MD5withRSA");
            signature.initVerify(publicKey);
            signature.update(hash.getBytes());
            bool= signature.verify(arr);
            System.out.println("jdk rsa verify:" + bool);

        }catch (Exception e){

        }
        return bool;
    }

    public static PublicKey jiexiPK(String key) throws Exception{
        key = key.replaceAll("-----BEGIN SSH2 PUBLIC KEY-----","");
        key = key.replaceAll("-----END SSH2 PUBLIC KEY-----","");
        KeyFactory kFactory = KeyFactory.getInstance("RSA", new BouncyCastleProvider());
        byte pub_llave[] =  new BASE64Decoder().decodeBuffer( key ) ;
        X509EncodedKeySpec spec =  new X509EncodedKeySpec(pub_llave);
        PublicKey pubkey = (PublicKey) kFactory.generatePublic(spec);

        return pubkey;
    }
}
