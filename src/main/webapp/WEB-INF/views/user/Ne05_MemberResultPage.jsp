<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<c:set var="guest" value="${false}" />
<c:if test="${not publicShare and not unavailable}">
    <c:set var="animalImage" value="${outVO.aniSrc}" />
    <c:set var="mbtiImage" value="${outVO.mbtiSrc}" />
</c:if>
<%@ include file="fortune-result.jspf" %>
