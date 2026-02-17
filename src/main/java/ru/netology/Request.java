package ru.netology;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Request {
    private final String method;
    private final String path;
    private final String rawPath;
    private final List<NameValuePair> queryParams;

    public Request(String method, String rawPath) {
        this.method = method;
        this.rawPath = rawPath;


        int queryStart = rawPath.indexOf('?');
        if (queryStart != -1) {
            this.path = rawPath.substring(0, queryStart);
            String queryString = rawPath.substring(queryStart + 1);
            this.queryParams = URLEncodedUtils.parse(queryString, StandardCharsets.UTF_8);
        } else {
            this.path = rawPath;
            this.queryParams = List.of();
        }
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getRawPath() {
        return rawPath;
    }


    public String getQueryParam(String name) {
        return queryParams.stream()
                .filter(param -> param.getName().equals(name))
                .map(NameValuePair::getValue)
                .findFirst()
                .orElse(null);
    }


    public Map<String, String> getQueryParams() {
        return queryParams.stream()
                .collect(Collectors.toMap(
                        NameValuePair::getName,
                        NameValuePair::getValue,
                        (v1, v2) -> v2
                ));
    }


    public List<NameValuePair> getQueryParamsList() {
        return queryParams;
    }


    public boolean hasQueryParams() {
        return !queryParams.isEmpty();
    }
}