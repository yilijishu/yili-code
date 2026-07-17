package com.yilijishu.code.bean;

import com.yilijishu.code.ann.SwaggerDescrEntity;
import com.yilijishu.code.utils.ClassUtils;
import com.yilijishu.code.utils.TableClassScanner;
import com.yilijishu.utils.CamelUnderUtil;
import com.yilijishu.utils.FileUtil;
import com.yilijishu.utils.PackageUtils;
import com.yilijishu.utils.YiliCodePathUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


public class CodeGenerate {

    private String buildPath;

    private String entityPackage;

    private List<String> ignoreNames;

    private Boolean swagger;


    private static final String STR_SERVICE = "service";
    private static final String STR_SERVICE_IMPL = "impl";
    private static final String STR_MANAGER = "manager";
    private static final String STR_MAPPER = "mapper";
    private static final String STR_DTO = "dto";
    private static final String STR_MAPTRUCT = "maptruct";
    private static final String STR_WEB = "web";


    public CodeGenerate(String buildPath, String entityPackage, List<String> ignoreNames, Boolean swagger) {
        this.buildPath = buildPath;
        this.entityPackage = entityPackage;
        this.ignoreNames = ignoreNames;
        this.swagger = swagger;
        if(this.ignoreNames == null) {
            this.ignoreNames = new ArrayList<>();
        }

        build();
    }


    public void build() {
        try {
            List<Class<?>> list = TableClassScanner.scanTableAnnotatedClasses(entityPackage);
            for (Class<?> beanClass : list) {
                String className = beanClass.getSimpleName();  //DEMO: User
                SwaggerDescrEntity swaggerDescrEntity = beanClass.getAnnotation(SwaggerDescrEntity.class);
                String title = "";
                if(swaggerDescrEntity != null) {
                    title = swaggerDescrEntity.value();
                }
                String classFullName = PackageUtils.getFullyQualifiedName(beanClass); //DEMO: com.yilijishu.user.entity.User
                String basePath = YiliCodePathUtils.rectification(YiliCodePathUtils.convertToPath(classFullName), 2); //DEMO:com/yilijishu/user
                String basePackage = YiliCodePathUtils.convertToPackage(basePath); //DEMO: com.yilijishu.user
                String baseFullPath = YiliCodePathUtils.join(buildPath, basePath); //DEMO: /Users/z/Document/.../main/java/com/yilijishu/user
                String serviceFullPath = YiliCodePathUtils.join(baseFullPath, STR_SERVICE).concat("/").concat(className).concat("Service.java");
                String serviceImplFullPath = YiliCodePathUtils.join(baseFullPath, STR_SERVICE + "/" + STR_SERVICE_IMPL).concat("/").concat(className).concat("ServiceImpl.java");
                String mapperFullPath = YiliCodePathUtils.join(baseFullPath, STR_MAPPER).concat("/").concat(className).concat("Mapper.java");
                String managerFullPath = YiliCodePathUtils.join(baseFullPath, STR_MANAGER).concat("/").concat(className).concat("Manager.java");

                String dtoFullPath = YiliCodePathUtils.join(baseFullPath, STR_DTO).concat("/").concat(className).concat("Dto.java");

                String mapFullPath = YiliCodePathUtils.join(baseFullPath, STR_MAPTRUCT).concat("/").concat(className).concat("Maptruct.java");

                String webFullPath = YiliCodePathUtils.join(baseFullPath, STR_WEB).concat("/").concat(className).concat("Controller.java");

                BuildCode buildCode = new BuildCode(swagger, title);

                //Dto
                String packageDto = basePackage.concat(".").concat(STR_DTO);
                String dto = buildCode.buildDto(className, packageDto, beanClass);

                if(!ignoreNames.contains(className.concat("Dto"))) {
                    FileUtil.writeFileWhenFileNotFound(dto, dtoFullPath);
                }

                //mapstruct
                String packageMap = basePackage.concat(".").concat(STR_MAPTRUCT);
                StringBuffer map = buildCode.buildMap(classFullName, className, packageDto, packageMap);
                if(!ignoreNames.contains(className.concat("Maptruct"))) {
                    FileUtil.writeFileWhenFileNotFound(map.toString(), mapFullPath);
                }



                //mapper
                String packageMapper = basePackage.concat(".").concat(STR_MAPPER);
                StringBuffer mapper = buildCode.buildMapper(classFullName, className, packageMapper);
                if(!ignoreNames.contains(className.concat("Mapper"))) {
                    FileUtil.writeFileWhenFileNotFound(mapper.toString(), mapperFullPath);
                }

                //manager
                String packageManager = basePackage.concat(".").concat(STR_MANAGER);
                String mapperFullClassName = packageMapper.concat(".").concat(className).concat("Mapper");
                StringBuffer manager = buildCode.buildManager(classFullName, className, packageManager, mapperFullClassName);
                if(!ignoreNames.contains(className.concat("Manager"))) {
                    FileUtil.writeFileWhenFileNotFound(manager.toString(), managerFullPath);
                }

                //service
                String packageService = basePackage.concat(".").concat(STR_SERVICE);
                StringBuffer service = buildCode.buildService(classFullName, className, packageService);
                if(!ignoreNames.contains(className.concat("Service"))) {
                    FileUtil.writeFileWhenFileNotFound(service.toString(), serviceFullPath);
                }

                //serviceImpl
                String packageServiceImpl = packageService.concat(".").concat(STR_SERVICE_IMPL);
                StringBuffer serviceImpl = buildCode.buildServiceImpl(classFullName, className, packageService, packageManager, packageServiceImpl);
                if(!ignoreNames.contains(className.concat("ServiceImpl"))) {
                    FileUtil.writeFileWhenFileNotFound(serviceImpl.toString(), serviceImplFullPath);
                }


                //web
                String packageWeb = basePackage.concat(".").concat(STR_WEB);
                StringBuffer web = buildCode.buildWeb(classFullName, className, packageDto, packageMap, packageService, packageWeb);
                if(!ignoreNames.contains(className.concat("Controller"))) {
                    FileUtil.writeFileWhenFileNotFound(web.toString(), webFullPath);
                }

            }
            System.out.println("代码生成完成");

        } catch (ClassNotFoundException e) {
            System.out.println("找不到Table类");
        } catch (Exception e) {
            System.out.println("找不到实体");
        }
    }



}
