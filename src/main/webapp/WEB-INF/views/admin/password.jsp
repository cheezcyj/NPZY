<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="title" value="비밀번호 변경"/>
<c:set var="active" value="password"/>
<%@ include file="shell-start.jspf" %>
<section class="panel settings">
    <h2>관리자 계정 · <c:out value="${adminName}"/></h2>
    <p class="muted">변경하면 모든 관리자 기기에서 다시 로그인해야 해요.</p>
    <form method="post" action="${CP}/admin/password.do">
        <input type="hidden" name="adminCsrf" value="${adminCsrf}">
        <div class="field">
            <label for="current">현재 비밀번호</label>
            <input type="password" name="current" id="current" autocomplete="current-password" maxlength="128" required>
        </div>
        <div class="field">
            <label for="replacement">새 비밀번호 <span class="muted">12~128자</span></label>
            <input type="password" name="replacement" id="replacement" autocomplete="new-password" minlength="12" maxlength="128" required>
        </div>
        <div class="field">
            <label for="confirm">새 비밀번호 확인</label>
            <input type="password" name="confirm" id="confirm" autocomplete="new-password" minlength="12" maxlength="128" required>
        </div>
        <c:if test="${not empty error}"><p role="alert" class="notice error"><c:out value="${error}"/></p></c:if>
        <button type="submit" class="btn primary">비밀번호 변경</button>
    </form>
</section>
<%@ include file="shell-end.jspf" %>
