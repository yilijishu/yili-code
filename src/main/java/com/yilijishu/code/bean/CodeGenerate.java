package com.yilijishu.code.bean;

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


    private static final String STR_SERVICE = "service";
    private static final String STR_SERVICE_IMPL = "impl";
    private static final String STR_MANAGER = "manager";
    private static final String STR_MAPPER = "mapper";
    private static final String STR_DTO = "dto";
    private static final String STR_MAPTRUCT = "maptruct";
    private static final String STR_WEB = "web";


    public CodeGenerate(String buildPath, String entityPackage, List<String> ignoreNames) {
        this.buildPath = buildPath;
        this.entityPackage = entityPackage;
        this.ignoreNames = ignoreNames;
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

                //Dto
                String packageDto = basePackage.concat(".").concat(STR_DTO);
                String dto = buildDto(className, packageDto, beanClass);

                if(!ignoreNames.contains(className.concat("Dto"))) {
                    FileUtil.writeFileWhenFileNotFound(dto, dtoFullPath);
                }

                //mapstruct
                String packageMap = basePackage.concat(".").concat(STR_MAPTRUCT);
                StringBuffer map = buildMap(classFullName, className, packageDto, packageMap);
                if(!ignoreNames.contains(className.concat("Maptruct"))) {
                    FileUtil.writeFileWhenFileNotFound(map.toString(), mapFullPath);
                }



                //mapper
                String packageMapper = basePackage.concat(".").concat(STR_MAPPER);
                StringBuffer mapper = buildMapper(classFullName, className, packageMapper);
                if(!ignoreNames.contains(className.concat("Mapper"))) {
                    FileUtil.writeFileWhenFileNotFound(mapper.toString(), mapperFullPath);
                }

                //manager
                String packageManager = basePackage.concat(".").concat(STR_MANAGER);
                String mapperFullClassName = packageMapper.concat(".").concat(className).concat("Mapper");
                StringBuffer manager = buildManager(classFullName, className, packageManager, mapperFullClassName);
                if(!ignoreNames.contains(className.concat("Manager"))) {
                    FileUtil.writeFileWhenFileNotFound(manager.toString(), managerFullPath);
                }

                //service
                String packageService = basePackage.concat(".").concat(STR_SERVICE);
                StringBuffer service = buildService(classFullName, className, packageService);
                if(!ignoreNames.contains(className.concat("Service"))) {
                    FileUtil.writeFileWhenFileNotFound(service.toString(), serviceFullPath);
                }

                //serviceImpl
                String packageServiceImpl = packageService.concat(".").concat(STR_SERVICE_IMPL);
                StringBuffer serviceImpl = buildServiceImpl(classFullName, className, packageService, packageManager, packageServiceImpl);
                if(!ignoreNames.contains(className.concat("ServiceImpl"))) {
                    FileUtil.writeFileWhenFileNotFound(serviceImpl.toString(), serviceImplFullPath);
                }


                //web
                String packageWeb = basePackage.concat(".").concat(STR_WEB);
                StringBuffer web = buildWeb(classFullName, className, packageDto, packageMap, packageService, packageWeb);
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


    /**
     * 生成DTO
     *
     * @param className  class名
     * @param packageDto package
     * @param cls        类
     * @return 字符串
     */
    public String buildDto(String className, String packageDto, Class<?> cls) {
        StringBuffer sbf = new StringBuffer();

        //-- package start
        sbf.append("package ").append(packageDto).append(";").append("\n");
        sbf.append("\n");
        //-- package end

        // import start
        sbf.append("import lombok.Data;\n");
        sbf.append("{IMPORT}\n");
        sbf.append("\n");
        // import end

        //class start
        sbf.append("\n");
        sbf.append("@Data").append("\n");
        sbf.append("public class ").append(className).append("Dto ").append(" {\n");
        sbf.append("\n");
        sbf.append("\n");
        List<Field> fieldList = ClassUtils.getAllFieldsIncludeSuper(cls);
        StringBuffer imports = new StringBuffer();
        for (Field field : fieldList) {
            // 生成 private 类型 字段名;
            String a = field.getType().getName();
            if (!a.startsWith("java.lang")) {
                imports.append("import ");
                imports.append(a);
                imports.append(";\n");
            }
            String line = String.format("    private %s %s;\n", field.getType().getSimpleName(), field.getName());
            sbf.append(line);
        }
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("}");
        sbf.append("\n");
        //class end
        return sbf.toString().replace("{IMPORT}", imports.toString());
    }

    /**
     * 生成manager文件
     *
     * @param entityFullName 实体全名
     * @param entityName     实体名
     * @param packageMap     map包名
     * @param packageDto  dto
     * @return code 字符串
     */
    public StringBuffer buildMap(String entityFullName, String entityName, String packageDto, String packageMap) {
        StringBuffer sbf = new StringBuffer();

        //-- package start
        sbf.append("package ").append(packageMap).append(";").append("\n");
        sbf.append("\n");
        //-- package end

        // import start
        sbf.append("import ").append(entityFullName).append(";\n");
        sbf.append("import org.mapstruct.Mapper;\n");
        sbf.append("import org.mapstruct.factory.Mappers;\n");
        sbf.append("import java.util.List;\n");
        sbf.append("import com.yilijishu.utils.jackson.LocalDateTimeMapper;\n");
        sbf.append("import ").append(packageDto).append(".").append(entityName).append("Dto").append(";\n");
        sbf.append("\n");
        // import end

        //class start
        sbf.append("\n");
        sbf.append("@Mapper(uses = LocalDateTimeMapper.class)\n");
        sbf.append("public interface ").append(entityName).append("Maptruct ").append(" {\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    " + entityName.concat("Maptruct") + " INSTANCE = Mappers.getMapper(" + entityName.concat("Maptruct") + ".class);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    " + entityName + " convert(" + entityName + "Dto p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    List<" + entityName + "> convert(List<" + entityName + "Dto> p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    " + entityName + "Dto reconvert(" + entityName + " p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    List<" + entityName + "Dto> reconvert(List<" + entityName + "> p);");

        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("}");
        sbf.append("\n");
        //class end
        return sbf;
    }

    /**
     *  生成web
     * @param entityFullName entity full name
     * @param entityName entity name
     * @param packageDto dto package
     * @param packageMap maptruct package
     * @param packageService package service
     * @param packageWeb package web
     * @return string
     */
    public StringBuffer buildWeb(String entityFullName, String entityName, String packageDto, String packageMap, String packageService, String packageWeb) {
        StringBuffer sbf = new StringBuffer();

        //-- package start
        sbf.append("package ").append(packageWeb).append(";").append("\n");
        sbf.append("\n");
        //-- package end

        // import start
        sbf.append("import ").append(entityFullName).append(";\n");
        sbf.append("import ").append(packageDto).append(".").append(entityName).append("Dto").append(";\n");
        sbf.append("import ").append(packageMap).append(".").append(entityName).append("Maptruct").append(";\n");
        sbf.append("import ").append(packageService).append(".").append(entityName).append("Service").append(";\n");
        sbf.append("import com.yilijishu.mybatis.entity.Page;\n");
        sbf.append("import com.yilijishu.mybatis.entity.PageData;\n");
        sbf.append("import com.yilijishu.utils.result.ApiResult;\n");
        sbf.append("import java.util.List;\n");
        sbf.append("import org.springframework.beans.factory.annotation.Autowired;\n");
        sbf.append("import org.springframework.web.bind.annotation.*;\n");
        sbf.append("\n");
        // import end

        //class start
        sbf.append("\n");
        sbf.append("@RestController\n");
        sbf.append("@RequestMapping(\"/"+ CamelUnderUtil.underName(entityName) +"\")\n");
        sbf.append("public class ").append(entityName).append("Controller ").append(" {\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Autowired\n");
        sbf.append("    private " + entityName + "Service service;\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @GetMapping\n");
        sbf.append("    public ApiResult<PageData<" + entityName + ">> query(" + entityName + "Dto q,\n");
        sbf.append("                                                              @RequestParam(value = \"pageNum\", defaultValue = \"1\", required = false) Integer pageNum,\n");
        sbf.append("                                                              @RequestParam(value = \"pageSize\", defaultValue = \"20\", required = false) Integer pageSize) {\n");
        sbf.append("        PageData<" + entityName + "> r = service.selectByPage(" + entityName + "Maptruct.INSTANCE.convert(q), new Page(pageNum, pageSize));\n");
        sbf.append("        PageData<" + entityName + "Dto> result = new PageData<>(" + entityName + "Maptruct.INSTANCE.reconvert(r.getData()), r.getPage());\n");
        sbf.append("        return ApiResult.resultSuccess(result);\n");
        sbf.append("    }\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @PostMapping\n");
        sbf.append("    public ApiResult<" + entityName + "Dto> saveAndUpdate(@RequestBody " + entityName + "Dto q) {\n");
        sbf.append("        " + entityName + " result = " + entityName + "Maptruct.INSTANCE.convert(q);\n");
        sbf.append("        if (q.getId() != null && q.getId() > 0) {\n");
        sbf.append("            service.update(result);\n");
        sbf.append("        } else {\n");
        sbf.append("            service.insert(result);\n");
        sbf.append("        }\n");
        sbf.append("        return ApiResult.resultSuccess(" + entityName + "Maptruct.INSTANCE.reconvert(result));\n");
        sbf.append("    }\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @GetMapping(\"/{id}\")\n");
        sbf.append("    public ApiResult<" + entityName + "Dto> get(@PathVariable(\"id\") Long id) {\n");
        sbf.append("        " + entityName + " p = new " + entityName + "();\n");
        sbf.append("        p.setId(id);\n");
        sbf.append("        " + entityName + " result = service.get(p);\n");
        sbf.append("        return ApiResult.resultSuccess(" + entityName + "Maptruct.INSTANCE.reconvert(result));\n");
        sbf.append("    }\n");
        sbf.append("\n");
        sbf.append("\n");

        sbf.append("}");
        sbf.append("\n");
        //class end
        return sbf;
    }

    /**
     * 生成manager文件
     *
     * @param entityFullName      实体全名
     * @param entityName          实体名
     * @param packageManager      manager包名
     * @param mapperClassFullName mapperclass全名
     * @return code 字符串
     */
    public StringBuffer buildManager(String entityFullName, String entityName, String packageManager, String mapperClassFullName) {
        StringBuffer sbf = new StringBuffer();

        //-- package start
        sbf.append("package ").append(packageManager).append(";").append("\n");
        sbf.append("\n");
        //-- package end

        // import start
        sbf.append("import com.yilijishu.mybatis.manager.BaseManager;\n");
        sbf.append("import ").append(entityFullName).append(";\n");
        sbf.append("import ").append(mapperClassFullName).append(";\n");
        sbf.append("import org.springframework.stereotype.Repository;\n");
        sbf.append("import org.springframework.transaction.annotation.Transactional;\n");
        sbf.append("\n");
        // import end

        //class start
        sbf.append("\n");
        sbf.append("@Transactional\n");
        sbf.append("@Repository\n");
        sbf.append("public class ").append(entityName).append("Manager ").append("extends ").append("BaseManager<").append(entityName).append(", ").append(entityName).append("Mapper").append("> {\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("}");
        sbf.append("\n");
        //class end
        return sbf;
    }

    /**
     * build mapper code
     *
     * @param classFullName 实体全路径com.yilijishu.entity.EntityName
     * @param className     EntityName
     * @param packageMapper 包名
     * @return 返回代码字符串
     */
    public StringBuffer buildMapper(String classFullName, String className, String packageMapper) {
        StringBuffer sbf = new StringBuffer();

        //-- package start
        sbf.append("package ").append(packageMapper).append(";").append("\n");
        sbf.append("\n");
        //-- package end

        // import start
        sbf.append("import org.apache.ibatis.annotations.*;\n");
        sbf.append("import com.yilijishu.mybatis.mapper.BaseMapper;\n");
        sbf.append("import ").append(classFullName).append(";").append("\n");
        sbf.append("\n");
        // import end

        //class start
        sbf.append("\n");
        sbf.append("@Mapper").append("\n");
        sbf.append("public interface ").append(className).append("Mapper ").append("extends ").append("BaseMapper<").append(className).append("> {\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("}");
        sbf.append("\n");
        //class end
        return sbf;
    }


    /**
     * empty service
     *
     * @param classFullName  class full name
     * @param className      className
     * @param packageService 包名
     * @return service code
     */
    public StringBuffer buildService(String classFullName, String className, String packageService) {
        StringBuffer sbf = new StringBuffer();

        //-- package start
        sbf.append("package ").append(packageService).append(";").append("\n");
        sbf.append("\n");
        //-- package end

        // import start
        sbf.append("import java.util.List;");
        sbf.append("\n");
        sbf.append("import com.yilijishu.mybatis.entity.Page;");
        sbf.append("\n");
        sbf.append("import com.yilijishu.mybatis.entity.PageData;");
        sbf.append("\n");
        sbf.append("import ".concat(classFullName).concat(";"));
        sbf.append("\n");
        sbf.append("\n");
        // import end

        //class start
        sbf.append("\n");
        sbf.append("public interface ");
        sbf.append(className);
        sbf.append("Service {");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    Integer insert(" + className + " p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    Integer insertAll(List<" + className + "> p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    Integer update(" + className + " p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    Integer updateAll(" + className + " p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    Integer delete(" + className + " p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    PageData<" + className + "> selectByPage(" + className + " p, Page page);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    List<" + className + "> select(" + className + " p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    " + className + " get(" + className + " p);");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("}");
        sbf.append("\n");
        //class end
        return sbf;
    }

    /**
     * empty service Impl
     *
     * @param classFullName      full class name
     * @param className          className
     * @param packageService     service
     * @param packageManager     manager
     * @param packageServiceImpl 包名
     * @return 返回文件字符串
     */
    public StringBuffer buildServiceImpl(String classFullName, String className, String packageService, String packageManager, String packageServiceImpl) {
        StringBuffer sbf = new StringBuffer();

        //-- package start
        sbf.append("package ").append(packageServiceImpl).append(";").append("\n");
        sbf.append("\n");
        //-- package end

        // import start

        sbf.append("import java.util.List;");
        sbf.append("\n");
        sbf.append("import com.yilijishu.mybatis.entity.Page;");
        sbf.append("\n");
        sbf.append("import com.yilijishu.mybatis.entity.PageData;");
        sbf.append("\n");
        sbf.append("import org.springframework.stereotype.Service;");
        sbf.append("\n");
        sbf.append("import org.springframework.beans.factory.annotation.Autowired;");
        sbf.append("\n");
        sbf.append("import ".concat(packageService).concat(".").concat(className).concat("Service;"));
        sbf.append("\n");
        sbf.append("import ".concat(packageManager).concat(".").concat(className).concat("Manager;"));
        sbf.append("\n");
        sbf.append("import ".concat(classFullName).concat(";"));
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        // import end

        //class start
        sbf.append("\n");
        sbf.append("@Service");
        sbf.append("\n");
        sbf.append("public class ");
        sbf.append(className);
        sbf.append("ServiceImpl implements ");
        sbf.append(className);
        sbf.append("Service {");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Autowired");
        sbf.append("\n");
        sbf.append("    private " + className + "Manager manager;");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public Integer insert(" + className + " p) {");
        sbf.append("\n");
        sbf.append("        return manager.insert(p);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public Integer insertAll(List<" + className + "> p) {");
        sbf.append("\n");
        sbf.append("        return manager.insertAll(p);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public Integer update(" + className + " p) {");
        sbf.append("\n");
        sbf.append("        return manager.update(p);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");

        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public Integer updateAll(" + className + " p) {");
        sbf.append("\n");
        sbf.append("        return manager.updateAll(p);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public Integer delete(" + className + " p) {");
        sbf.append("\n");
        sbf.append("        return manager.delete(p);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public PageData<" + className + "> selectByPage(" + className + " p, Page page) {");
        sbf.append("\n");
        sbf.append("        return manager.selectPage(p, page);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public List<" + className + "> select(" + className + " p) {");
        sbf.append("\n");
        sbf.append("        return manager.select(p);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");
        sbf.append("\n");
        sbf.append("    @Override");
        sbf.append("\n");
        sbf.append("    public " + className + " get(" + className + " p) {");
        sbf.append("\n");
        sbf.append("        return manager.get(p);");
        sbf.append("\n");
        sbf.append("    }");
        sbf.append("\n");
        sbf.append("}");
        sbf.append("\n");
        //class end
        return sbf;
    }
}
