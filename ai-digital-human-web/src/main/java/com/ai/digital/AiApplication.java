package com.ai.digital;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;


@Slf4j
@EnableAsync
@SpringBootApplication
@MapperScan("com.ai.digital.mapper")
public class AiApplication {


	/**
	 * 启动
	 * @param args
	 *   man参数
	 */
	public static void main(String[] args) {
		SpringApplication.run(AiApplication.class, args);
		log.info("##############AI数字人服务启动成功！！！##############");
	}
}
