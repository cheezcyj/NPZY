<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<c:set var="guest" value="${true}" />
<c:set var="animalImage" value="${outVO.aniSrc}" />
<c:set var="mbtiImage" value="${outVO.mbtiSrc}" />
<%@ include file="fortune-result.jspf" %>
