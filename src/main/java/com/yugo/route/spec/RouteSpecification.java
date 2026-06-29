package com.yugo.route.spec;

import com.yugo.route.dto.request.filter.RouteFilterRequest;
import com.yugo.route.model.Route;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.UUID;

public class RouteSpecification {
    private RouteSpecification() {
    }

    public static Specification<Route> withFilter(RouteFilterRequest filter) {
        return Specification.allOf(
                hasRouteId(filter.getRouteId()),
                hasName(filter.getName()),
                hasCode(filter.getCode())
        );
    }

    private static Specification<Route> hasRouteId(UUID routeId) {
        return (root, query, cb) ->
                routeId == null ? null : cb.equal(root.get("routeId"), routeId);
    }

    private static Specification<Route> hasName(String name) {
        return (root, query, cb) ->
                !StringUtils.hasText(name) ? null :
                        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    private static Specification<Route> hasCode(String code) {
        return (root, query, cb) ->
                !StringUtils.hasText(code) ? null :
                        cb.like(cb.lower(root.get("code")), "%" + code.toLowerCase() + "%");
    }
}