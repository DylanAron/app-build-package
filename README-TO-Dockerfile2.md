# 本地化打包说明
在执行 Dockerfile2 打包镜像是，需要配置一些前置命令

1. 前置名配置如下，共3个

 ![Before Launch 配置截图](documents/images/img1.png)
   
 a. 配置第1个 run  expect toll : npm install

 ![Before Launch 配置截图](documents/images/img2.png)

 b. 配置第2个 run  expect toll : npm run build

 ![Before Launch 配置截图](documents/images/img3.png)

 c. 配置第3个 maven global 命令:  clean package -DskipTest=true

 ![Before Launch 配置截图](documents/images/img4.png)
 
2. 配置完后在后台的 pom文件需要配置打jar前的复制命令

   ![Before Launch 配置截图](documents/images/img5.png)
