package com.example.constant;

/**
 * 项目常量类
 * 定义业务常量和测试常量，避免魔法数字
 */
public final class Constants {

    private Constants() {
    }

    public static final class DepartmentId {
        private DepartmentId() {
        }

        public static final int COMPUTER = 1;
        public static final int MATH = 2;
        public static final int FOREIGN_LANGUAGE = 3;
    }

    public static final class DefaultValue {
        private DefaultValue() {
        }

        public static final int MIN_AGE = 0;
        public static final int MAX_AGE = 150;
        public static final int DEFAULT_DEPT_ID = DepartmentId.COMPUTER;
    }

    public static final class TestData {
        private TestData() {
        }

        public static final int TEACHER_COUNT = 7;
        public static final int DEPARTMENT_COUNT = 3;

        public static final int DEPT_1_TEACHER_COUNT = 3;
        public static final int DEPT_2_TEACHER_COUNT = 2;
        public static final int DEPT_3_TEACHER_COUNT = 2;

        public static final int TEACHER_1_ID = 1;
        public static final String TEACHER_1_NAME = "张三";
        public static final int TEACHER_1_AGE = 35;
        public static final int TEACHER_1_DEPT_ID = DepartmentId.COMPUTER;

        public static final int TEACHER_2_ID = 2;
        public static final String TEACHER_2_NAME = "李四";
        public static final int TEACHER_2_AGE = 42;
        public static final int TEACHER_2_DEPT_ID = DepartmentId.COMPUTER;

        public static final int TEACHER_3_ID = 3;
        public static final String TEACHER_3_NAME = "王五";
        public static final int TEACHER_3_AGE = 28;
        public static final int TEACHER_3_DEPT_ID = DepartmentId.COMPUTER;

        public static final int TEACHER_5_ID = 5;
        public static final String TEACHER_5_NAME = "钱七";
        public static final int TEACHER_5_AGE = 45;
        public static final int TEACHER_5_DEPT_ID = DepartmentId.MATH;

        public static final String DEPT_1_NAME = "计算机学院";
        public static final String DEPT_1_LOCATION = "A楼";

        public static final String DEPT_2_NAME = "数学学院";
        public static final String DEPT_2_LOCATION = "B楼";

        public static final String DEPT_3_NAME = "外语学院";
        public static final String DEPT_3_LOCATION = "C楼";
    }

    public static final class QueryParam {
        private QueryParam() {
        }

        public static final String PARAM_DEPT_ID = "deptId";
        public static final String PARAM_MIN_AGE = "minAge";
        public static final String PARAM_MAX_AGE = "maxAge";
        public static final String PARAM_NAME = "name";
        public static final String PARAM_ORDER_BY = "orderBy";
        public static final String PARAM_LIST = "list";
    }

    public static final class OrderField {
        private OrderField() {
        }

        public static final String ID = "id";
        public static final String NAME = "name";
        public static final String AGE = "age";
        public static final String DEPT_ID = "dept_id";
        public static final String DEFAULT = ID;

        public static final java.util.Set<String> ALLOWED_ORDER_FIELDS = java.util.Collections.unmodifiableSet(
                java.util.Arrays.asList(ID, NAME, AGE, DEPT_ID).stream().collect(java.util.stream.Collectors.toSet())
        );
    }

    public static final class BatchConfig {
        private BatchConfig() {
        }

        public static final int DEFAULT_BATCH_SIZE = 100;

        public static final int MAX_SQL_LENGTH = 1000000;
    }
}
