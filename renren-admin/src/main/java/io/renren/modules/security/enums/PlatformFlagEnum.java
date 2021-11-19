package io.renren.modules.security.enums;

public enum PlatformFlagEnum {
    NXDSJ("农信大数据", "1000000000000004865");



    private String name;
    private String value;
    private PlatformFlagEnum(String name, String value) {
        this.name = name;
        this.value = value;
    }
    public String getName() {
        return name;
    }
    public String getValue() {
        return value;
    }
}
