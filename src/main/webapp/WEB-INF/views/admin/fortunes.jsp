<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="title" value="운세 문구 관리"/>
<c:set var="active" value="fortunes"/>
<%@ include file="shell-start.jspf" %>
<c:if test="${not empty fortuneNotice}">
    <p class="notice" role="status"><c:out value="${fortuneNotice}"/></p>
</c:if>
<section class="panel fortune-list" aria-label="운세 문구 검색과 목록">
    <form class="toolbar" action="${CP}/admin/fortunes.do" method="get" role="search">
        <div class="field fortune-search">
            <label for="fortune-query">문구 또는 번호</label>
            <input id="fortune-query" type="search" name="q" value="<c:out value='${query}'/>" maxlength="100">
        </div>
        <div class="field">
            <label for="fortune-filter">운세 종류</label>
            <select id="fortune-filter" name="type">
                <option value="">전체</option>
                <c:forEach var="option" items="${fortuneTypes}">
                    <option value="${option.key}" ${filterType eq option.key ? 'selected' : ''}>${option.value}</option>
                </c:forEach>
            </select>
        </div>
        <button class="btn primary" type="submit">검색</button>
        <c:if test="${not empty query or not empty filterType or not empty listError}">
            <a class="btn" href="${CP}/admin/fortunes.do">초기화</a>
        </c:if>
    </form>
    <div class="panel-head">
        <h2>${empty query and empty filterType ? '전체 문구' : '검색 결과'}
            <c:if test="${empty listError}"><span class="muted fortune-total">${total}건</span></c:if>
        </h2>
        <c:url var="newUrl" value="/admin/fortuneNew.do">
            <c:if test="${not empty filterType}"><c:param name="type" value="${filterType}"/></c:if>
        </c:url>
        <a class="btn primary" href="<c:out value='${newUrl}'/>">문구 추가</a>
    </div>
    <c:choose>
        <c:when test="${not empty listError}">
            <p class="notice error" role="alert"><c:out value="${listError}"/></p>
        </c:when>
        <c:when test="${empty readings}">
            <p class="empty">${empty query and empty filterType ? '아직 등록된 문구가 없어요.' : '조건에 맞는 문구가 없어요. 검색어나 운세 종류를 바꿔 보세요.'}</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table aria-label="운세 문구 목록">
                    <thead>
                        <tr>
                            <th scope="col">번호</th>
                            <th scope="col">종류</th>
                            <th scope="col">운세 문구</th>
                            <th scope="col">관리</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="row" items="${readings}">
                            <c:url var="editUrl" value="/admin/fortuneEdit.do">
                                <c:param name="seq" value="${row.seq}"/>
                                <c:param name="q" value="${query}"/>
                                <c:param name="filterType" value="${filterType}"/>
                                <c:param name="page" value="${currentPage}"/>
                            </c:url>
                            <tr>
                                <th scope="row" class="muted">${row.seq}</th>
                                <td>${fortuneTypes[row.type]}</td>
                                <td class="fortune-preview"><span><c:out value="${row.luck}"/></span></td>
                                <td><a class="btn" href="<c:out value='${editUrl}'/>" aria-label="${row.seq}번 ${fortuneTypes[row.type]} 문구 수정">수정</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <c:if test="${pageCount gt 1}">
                <c:url var="pageUrl" value="/admin/fortunes.do">
                    <c:param name="q" value="${query}"/>
                    <c:param name="type" value="${filterType}"/>
                </c:url>
                <nav class="pager" aria-label="운세 문구 목록 페이지">
                    <c:if test="${currentPage gt 1}">
                        <a class="btn" rel="prev" href="<c:out value='${pageUrl}'/>&amp;page=${currentPage - 1}">이전</a>
                    </c:if>
                    <c:forEach var="number" begin="${firstPage}" end="${lastPage}">
                        <c:choose>
                            <c:when test="${number eq currentPage}">
                                <span aria-current="page">${number}</span>
                            </c:when>
                            <c:otherwise>
                                <a class="btn" aria-label="${number}페이지" href="<c:out value='${pageUrl}'/>&amp;page=${number}">${number}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                    <c:if test="${currentPage lt pageCount}">
                        <a class="btn" rel="next" href="<c:out value='${pageUrl}'/>&amp;page=${currentPage + 1}">다음</a>
                    </c:if>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="shell-end.jspf" %>
