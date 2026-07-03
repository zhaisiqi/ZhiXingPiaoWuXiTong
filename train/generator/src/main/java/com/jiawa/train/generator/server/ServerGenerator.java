package com.jiawa.train.generator.server;

import com.jiawa.train.generator.util.DbUtil;
import com.jiawa.train.generator.util.Field;
import com.jiawa.train.generator.util.FreemarkerUtil;
import freemarker.template.TemplateException;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Node;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ServerGenerator {
    //要生成vue的路径
    static boolean readOnly = false;
    static String vuePath = "D:/Develop/Vscode-develop/vue_admin/src/views/business/";
    //要生成server文件的路径,注意train_member,其余的没有train_前缀
    static String serverPath = "business/src/main/java/com/jiawa/train/[module]/";
    //要读取的pom.xml文件
    static String pomPath = "generator\\pom.xml";

    public static void main(String[] args) throws Exception {
        //获取指定配置文件的路径
        String generatorPath = getGeneratorPath();
        // 获取要生成模块的名称
        String module = generatorPath.replace("src/main/resources/generator-config-", "").replace(".xml", "");
        System.out.println("module: " + module);
        //进行路径替换
        serverPath = serverPath.replace("[module]", module);
        System.out.println("serverPath: " + serverPath);

        //使用dom4j进行读取generator-config.xml中的table信息，知道要生成的是哪个表
        Document document = new SAXReader().read("generator/" + generatorPath);
        //使用xpath表达式进行读取table的信息
        Node table = document.selectSingleNode("//table");
        System.out.println(table);
        //获取tableName和domainObjectName的值
        Node tableName = table.selectSingleNode("@tableName");
        Node domainObjectName = table.selectSingleNode("@domainObjectName");
        System.out.println(tableName.getText() + "/" + domainObjectName.getText());

        // 为DbUtil设置数据源
        Node connectionURL = document.selectSingleNode("//@connectionURL");
        Node userId = document.selectSingleNode("//@userId");
        Node password = document.selectSingleNode("//@password");
        System.out.println("url: " + connectionURL.getText());
        System.out.println("user: " + userId.getText());
        System.out.println("password: " + password.getText());
        DbUtil.url = connectionURL.getText();
        DbUtil.user = userId.getText();
        DbUtil.password = password.getText();

        // 对获取的数据进行处理
        // Domain = JiawaTest
        String Domain = domainObjectName.getText();
        // domain = jiawaTest
        String domain = Domain.substring(0, 1).toLowerCase() + Domain.substring(1);
        // do_main = jiawa-test
        String do_main = tableName.getText().replaceAll("_", "-");

        String tableNameCn = DbUtil.getTableComment(tableName.getText());
        List<Field> fieldList = DbUtil.getColumnByTableName(tableName.getText());
        Set<String> typeSet = getJavaTypes(fieldList);

        // 组装参数
        Map<String, Object> param = new HashMap<>();
        param.put("module", module);
        param.put("Domain", Domain);
        param.put("domain", domain);
        param.put("do_main", do_main);
        param.put("tableNameCn", tableNameCn);
        param.put("fieldList", fieldList);
        param.put("typeSet", typeSet);
        param.put("readOnly", readOnly);
        System.out.println("组装参数：" + param);
        gen(Domain, param, "controller/admin", "adminController");
        genVue(Domain, param);
//        gen(Domain, param, "service", "service");
//        gen(Domain, param, "req", "saveReq");
//        gen(Domain, param, "req", "queryReq");
//        gen(Domain, param, "resp", "queryResp");

    }

    //根据指定的路径进行生成文件
    private static void gen(String Domain, Map<String, Object> param, String packageName, String target) throws IOException, TemplateException {
        FreemarkerUtil.initConfig(target + ".ftl");
        String toPath = serverPath + packageName + "/";
        //在创建管理端的Controller时，需要将下面的进行注释，然后自己创建admin
        new File(toPath).mkdirs();
        String Target = target.substring(0, 1).toUpperCase() + target.substring(1);
        String fileName = toPath + Domain + Target + ".java";
        System.out.println("开始生成：" + fileName);
        FreemarkerUtil.generator(fileName, param);
    }
    //根据指定路径生成vue前端文件
    private static void genVue(String Domain, Map<String, Object> param) throws IOException, TemplateException {
        FreemarkerUtil.initConfig("vue.ftl");
        new File(vuePath).mkdirs();
        String fileName = vuePath + Domain + ".vue";
        System.out.println("开始生成：" + fileName);
        FreemarkerUtil.generator(fileName, param);
    }

    // 使用dom4j进行读取pom.xml中的生成器路径，然后将路径进行返回
    private static String getGeneratorPath() throws DocumentException {
        //dom4j的解析器
        SAXReader saxReader = new SAXReader();
        //设置命名空间.命名空间可以标识pom.xml
        Map<String, String> map = new HashMap<String, String>();
        map.put("pom", "http://maven.apache.org/POM/4.0.0");
        //设置命名空间的地址
        saxReader.getDocumentFactory().setXPathNamespaceURIs(map);
        //使用dom4j进行读取xml文件将其转为document对象
        Document document = saxReader.read(pomPath);
        //使用xpath表达式进行读取
        Node node = document.selectSingleNode("//pom:configurationFile");
        //输出对应节点的文本内容
        System.out.println(node.getText());
        return node.getText();
    }

    /**
     * 获取所有的Java类型，使用Set去重
     */
    private static Set<String> getJavaTypes(List<Field> fieldList) {
        Set<String> set = new HashSet<>();
        for (int i = 0; i < fieldList.size(); i++) {
            Field field = fieldList.get(i);
            set.add(field.getJavaType());
        }
        return set;
    }
}
