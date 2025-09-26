package com.example.AS1.controller;

import com.alibaba.fastjson.JSONObject;
import com.example.AS1.common.Result;
import com.example.AS1.crypto.Test;
import com.example.AS1.entity.Cert;
import com.example.AS1.entity.UpdateCert;
import com.example.AS1.service.Tools;
import com.example.AS1.utils.HttpCallOtherInterfaceUtils;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Calendar;

@RestController
//接口的路由是/user
@RequestMapping("/as2")
public class ASController {

    private static final String type="Domain B ";

    @PutMapping
    public Result<?> create(@RequestBody Cert cert) throws Exception{

        String name=cert.getName();
        String pk=cert.getPk();
        String ctHash=cert.getCtHash();
        String ctSignature=cert.getCtSignature();

        Calendar calendar= Calendar.getInstance();
        SimpleDateFormat dateFormat= new SimpleDateFormat("yyyy-MM-dd :hh:mm:ss");
        String time=dateFormat.format(calendar.getTime());

        Test test=new Test();
        test.test();

        String newType=type+name+": "+ctHash;

        Tools tools=new Tools();

        if(tools.verfiySignature(ctHash,ctSignature,pk)){
            String jsonText="{'key':'"+ctHash+"','type':'"+newType+"','time':'"+time+"'}";
            JSONObject json = (JSONObject) JSONObject.parse(jsonText);
            String sr = HttpCallOtherInterfaceUtils.callOtherInterface2(json, "9576", "/cert2/");
            System.out.println(sr);
        }
        else{
            return Result.error("500","签名验证失败！");
        }

        return Result.success();
    }

    @PostMapping
    public Result<?> update(@RequestBody UpdateCert updateCert) throws Exception{
        String name=updateCert.getName();
        String pk=updateCert.getPk();
        String ctHash=updateCert.getCtHash();
        String ctSignature=updateCert.getCtSignature();
        String ctOldHash=updateCert.getCtOldHash();

        System.out.println(name);

        Calendar calendar= Calendar.getInstance();
        SimpleDateFormat dateFormat= new SimpleDateFormat("yyyy-MM-dd :hh:mm:ss");
        String time=dateFormat.format(calendar.getTime());

        String newType=type+name+": "+ctHash;

        Tools tools=new Tools();

        if(tools.verfiySignature(ctHash,ctSignature,pk)){
            // 删除旧的证书hash值
            String sr1 = HttpCallOtherInterfaceUtils.callOtherInterface3("9576", "/cert2/"+ctOldHash);
            System.out.println(sr1);

            // 生成新的证书hash值
            String jsonText="{'key':'"+ctHash+"','type':'"+newType+"','time':'"+time+"'}";
            JSONObject json = (JSONObject) JSONObject.parse(jsonText);
            String sr = HttpCallOtherInterfaceUtils.callOtherInterface2(json, "9576", "/cert2/");
            System.out.println(sr);
        }
        else{
            return Result.error("500","更新用户证书失败！");
        }

        return Result.success("更新成功");
    }

    @DeleteMapping("/{hash}")
    public Result<?> delete(@PathVariable String hash) {
        String sr = HttpCallOtherInterfaceUtils.callOtherInterface3("9576", "/cert2/"+hash);
        System.out.println(sr);
        return Result.success();
    }

    @GetMapping("/{hash}")
    public Result<?> query(@PathVariable String hash) {
        String sr = HttpCallOtherInterfaceUtils.callOtherInterface4("9576", "/cert2/"+hash);
        System.out.println(sr);
        return Result.success(sr);
    }
}
