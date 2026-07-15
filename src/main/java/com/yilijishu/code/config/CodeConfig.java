package com.yilijishu.code.config;

import com.yilijishu.code.bean.CodeGenerate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CodeConfig {

    @Value("${com.yilijishu.code.generate.build.path:''}")
    private String buildPath;

    @Value("${com.yilijishu.code.generate.build.entity-package:''}")
    private String entityPackage;

    @Value("${com.yilijishu.code.generate.build.ignore-names:}")
    private List<String> ignoreNames;


    @Bean
    @ConditionalOnProperty(name = "com.yilijishu.code.generate.enabled", havingValue = "true")
    public CodeGenerate codeGenerate(){
        CodeGenerate codeGenerate = new CodeGenerate(buildPath, entityPackage, ignoreNames);
        return codeGenerate;
    }

}
