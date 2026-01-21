package com.ai.digital.common.config;
import com.ai.digital.common.handler.MetaHandler;
import com.ai.digital.common.interceptor.SqlLogInterceptor;
import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;
import java.util.Collections;

@Configuration
@MapperScan(
        basePackages = "com.ai.digital.mapper.primary",
        sqlSessionFactoryRef = "primarySqlSessionFactory"
)
public class PrimaryDataSourceConfig {


    @Bean
    @Primary
    public SqlSessionTemplate sqlSessionTemplate(
            SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(
                sqlSessionFactory,
                ExecutorType.SIMPLE
        );
    }

    @Bean
    @ConfigurationProperties("spring.datasource.primary")
    public DataSource primaryDataSource(SqlLogInterceptor sqlLogInterceptor) {
        //return DataSourceBuilder.create().build();
        DruidDataSource ds = new DruidDataSource();
        ds.setProxyFilters(Collections.singletonList(sqlLogInterceptor));
        return ds;

    }

    @Bean
    public SqlSessionFactory primarySqlSessionFactory(@Qualifier("primaryDataSource") DataSource dataSource, MybatisPlusInterceptor mybatisPlusInterceptor) throws Exception {
        MybatisSqlSessionFactoryBean factoryBean = new MybatisSqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        factoryBean.setMapperLocations(
                new PathMatchingResourcePatternResolver()
                        .getResources("classpath:mapper/primary/*.xml")
        );
        // 启用 MP 全局配置（可选）
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setCacheEnabled(true); // 开启二级缓存
        configuration.setDefaultExecutorType(ExecutorType.BATCH); // 默认批量执行
        configuration.setJdbcTypeForNull(JdbcType.NULL); // null 值处理
        configuration.setAggressiveLazyLoading(true);        // 激进懒加载
        configuration.setSafeRowBoundsEnabled(true);         // RowBounds 分页安全
        configuration.setUseActualParamName(true);           // 使用实际参数名
        if (mybatisPlusInterceptor != null) {
            configuration.addInterceptor(mybatisPlusInterceptor);
        }
        factoryBean.setConfiguration(configuration);
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setMetaObjectHandler(new MetaHandler());
        globalConfig.setBanner(false);
        factoryBean.setGlobalConfig(globalConfig);

        return factoryBean.getObject();
    }

    @Bean
    public PlatformTransactionManager orderTransactionManager(@Qualifier("primaryDataSource") DataSource ds) {
        return new DataSourceTransactionManager(ds);
    }
}