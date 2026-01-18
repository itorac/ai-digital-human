package com.ai.digital.common.interceptor;

import cn.hutool.core.util.StrUtil;
import com.alibaba.druid.DbType;
import com.alibaba.druid.filter.FilterChain;
import com.alibaba.druid.filter.FilterEventAdapter;
import com.alibaba.druid.proxy.jdbc.JdbcParameter;
import com.alibaba.druid.proxy.jdbc.ResultSetProxy;
import com.alibaba.druid.proxy.jdbc.StatementProxy;
import com.alibaba.druid.sql.SQLUtils;
import lombok.extern.slf4j.Slf4j;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class SqlLogInterceptor extends FilterEventAdapter {

    private static final SQLUtils.FormatOption FORMAT_OPTION = new SQLUtils.FormatOption(false, false);

    private static final List<String> SQL_LOG_EXCLUDE = new ArrayList<>(Arrays.asList("ACT_RU_JOB", "ACT_RU_TIMER_JOB"));

    @Override
    protected void statementExecuteBatchAfter(StatementProxy statement, int[] result) {
        statement.getLastExecuteTimeNano();
    }

    @Override
    protected void statementExecuteBatchBefore(StatementProxy statement) {
        statement.getLastExecuteTimeNano();
    }

    @Override
    protected void statementExecuteAfter(StatementProxy statement, String sql, boolean result) {
        statement.getLastExecuteTimeNano();
    }

    @Override
    protected void statementExecuteBefore(StatementProxy statement, String sql) {
        statement.getLastExecuteTimeNano();
    }

    @Override
    protected void statementExecuteQueryAfter(StatementProxy statement, String sql, ResultSetProxy resultSet) {
        statement.getLastExecuteTimeNano();
    }

    @Override
    protected void statementExecuteQueryBefore(StatementProxy statement, String sql) {
        statement.getLastExecuteTimeNano();
    }

    @Override
    protected void statementExecuteUpdateAfter(StatementProxy statement, String sql, int updateCount) {
        statement.getLastExecuteTimeNano();
    }

    @Override
    protected void statementExecuteUpdateBefore(StatementProxy statement, String sql) {
        statement.getLastExecuteTimeNano();
    }


    @Override
    public void statement_close(FilterChain chain, StatementProxy statement) throws SQLException {
        if (!log.isInfoEnabled()) {
            chain.statement_close(statement);
            return;
        }
        String sql = statement.getBatchSql();
        if (StrUtil.isEmpty(sql)) {
            chain.statement_close(statement);
            return;
        }
        if (excludeSql(sql)) {
            chain.statement_close(statement);
            return;
        }
        int parameterSize = statement.getParametersSize();
        List<Object> parameters = new ArrayList<>(parameterSize);
        for (int i = 0; i < parameterSize; i++) {
            JdbcParameter jdbcParam = statement.getParameter(i);
            parameters.add(jdbcParam != null ? jdbcParam.getValue() : null);
        }
        String dbType = statement.getConnectionProxy().getDirectDataSource().getDbType();
        String formattedSql = SQLUtils.format(sql, DbType.of(dbType), parameters, FORMAT_OPTION);
        printSql(formattedSql, statement);
        chain.statement_close(statement);
    }

    private static void printSql(String sql, StatementProxy statement) {
        String sqlLogger = "\n\n================== Sql Start ============" +
                "\nExecute SQL: {}" +
                "\nExecute Time: {}" +
                "\n================== Sql End ============\n";
        log.info(sqlLogger, sql, formatSql(statement.getLastExecuteTimeNano()));

    }

    private static boolean excludeSql(String sql) {
        for (String excude : SQL_LOG_EXCLUDE) {
            if (sql.contains(excude)) {
                return true;
            }
        }
        return false;
    }


    public static String formatSql(long nanos) {
        if (nanos < 1) {
            return "0ms";
        }
        double millis = (double) nanos / (1000 * 1000);
        if (millis > 1000) {
            return String.format("%.3fs", millis / 1000);
        } else {
            return String.format("%.3fms", millis);
        }
    }
}
