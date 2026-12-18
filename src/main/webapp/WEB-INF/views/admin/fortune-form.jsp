<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="title" value="${editing ? '운세 문구 수정' : '운세 문구 추가'}"/>
<c:set var="active" value="fortunes"/>
<%@ include file="shell-start.jspf" %>
<c:url var="backUrl" value="/admin/fortunes.do">
    <c:param name="q" value="${query}"/>
    <c:param name="type" value="${editing ? filterType : selectedType}"/>
    <c:param name="page" value="${currentPage}"/>
</c:url>
<section class="panel fortune-editor" aria-label="운세 문구 작성">
    <c:if test="${not empty formError}">
        <p class="notice error" role="alert"><c:out value="${formError}"/></p>
    </c:if>
    <c:choose>
        <c:when test="${editing and empty reading}">
            <c:if test="${not empty draft}">
                <label class="field">작성한 문구<textarea rows="6" readonly><c:out value="${draft}"/></textarea></label>
            </c:if>
            <a class="btn" href="<c:out value='${backUrl}'/>">목록으로</a>
        </c:when>
        <c:otherwise>
            <form action="${CP}/admin/${editing ? 'fortuneEdit' : 'fortuneNew'}.do" method="post" id="fortune-editor">
                <input type="hidden" name="adminCsrf" value="<c:out value='${requestScope.adminCsrf}'/>">
                <c:choose>
                    <c:when test="${editing}">
                        <input type="hidden" name="seq" value="${reading.seq}">
                        <c:if test="${not conflict}">
                            <input type="hidden" name="rowVersion" value="${reading.rowVersion}">
                        </c:if>
                        <input type="hidden" name="q" value="<c:out value='${query}'/>">
                        <input type="hidden" name="filterType" value="${filterType}">
                        <input type="hidden" name="page" value="${currentPage}">
                        <h2>${fortuneTypes[reading.type]} <span class="muted fortune-total">${reading.seq}번</span></h2>
                        <c:if test="${conflict}">
                            <div class="field">
                                <label for="current-luck">현재 저장된 문구</label>
                                <textarea id="current-luck" rows="5" readonly><c:out value="${reading.luck}"/></textarea>
                            </div>
                        </c:if>
                    </c:when>
                    <c:otherwise>
                        <div class="field">
                            <label for="fortune-type">운세 종류</label>
                            <select id="fortune-type" name="type" required>
                                <option value="">종류 선택</option>
                                <c:forEach var="option" items="${fortuneTypes}">
                                    <option value="${option.key}" ${selectedType eq option.key ? 'selected' : ''}>${option.value}</option>
                                </c:forEach>
                            </select>
                        </div>
                    </c:otherwise>
                </c:choose>
                <div class="field">
                    <label for="fortune-luck">${conflict ? '작성한 문구' : '운세 문구'}</label>
                    <textarea id="fortune-luck" name="luck" required rows="7" aria-describedby="fortune-byte-hint" data-max-bytes="${maxBytes}"><c:out value="${draft}"/></textarea>
                    <span class="muted" id="fortune-byte-hint">최대 4,000바이트</span>
                </div>
                <p class="muted">이미 저장된 운세 기록에는 영향을 주지 않아요.</p>
                <div class="fortune-actions">
                    <a class="btn" href="<c:out value='${backUrl}'/>">목록으로</a>
                    <c:choose>
                        <c:when test="${conflict}">
                            <a class="btn primary" href="${CP}/admin/fortuneEdit.do?seq=${reading.seq}" target="_blank" rel="noopener noreferrer">새 창에서 최신 문구 수정</a>
                        </c:when>
                        <c:otherwise>
                            <button type="submit" class="btn primary">${editing ? '수정 저장' : '문구 추가'}</button>
                        </c:otherwise>
                    </c:choose>
                </div>
            </form>
            <script defer src="${CP}/resources/js/admin-fortunes.js"></script>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="shell-end.jspf" %>
