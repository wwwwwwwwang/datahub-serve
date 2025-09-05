package net.qrxa.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RouterVo {
    
    /**
     * 路由名字
     */
    private String name;

    /**
     * 路由地址
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 重定向地址
     */
    private String redirect;

    /**
     * 是否隐藏路由
     */
    private Boolean hidden;
    /**
     * 是否缓存
     */
    private Boolean keepAlive;

    /**
     * 路由的元信息
     */
    private MetaVo meta;

    /**
     * 子路由
     */
    private List<RouterVo> children;

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class MetaVo {
        /**
         * 设置该路由在侧边栏和面包屑中展示的名字
         */
        private String title;

        /**
         * 设置该路由的图标
         */
        private String icon;

        /**
         * 是否缓存
         */
        private Boolean keepAlive;

        /**
         * 权限标识集合
         */
        private Set<String> perms;

        public MetaVo(String title, String icon, Boolean keepAlive, Set<String> perms) {
            this.title = title;
            this.icon = icon;
            this.keepAlive = keepAlive;
            this.perms = perms;
        }
    }
} 