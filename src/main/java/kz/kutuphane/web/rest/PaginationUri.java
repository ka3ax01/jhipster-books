package kz.kutuphane.web.rest;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.StringUtils;
import org.springframework.web.util.ForwardedHeaderUtils;
import org.springframework.web.util.UriComponentsBuilder;

final class PaginationUri {

    private PaginationUri() {}

    static UriComponentsBuilder fromRequest(ServerHttpRequest request) {
        var uri = request.getURI();
        var headers = request.getHeaders();
        var info = StringUtils.hasText(headers.getFirst("Forwarded"))
            ? ForwardedHeaderUtils.parseStandardHeader(uri, headers)
            : ForwardedHeaderUtils.parseXForwardedHeaders(uri, headers);
        return info.uriComponentsBuilder();
    }
}
