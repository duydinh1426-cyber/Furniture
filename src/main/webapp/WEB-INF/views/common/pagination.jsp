<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${param.totalPages > 1}">
    <nav class="pagination" aria-label="Phân trang">
        <c:forEach begin="1" end="${param.totalPages}" var="pageNumber">
            <c:url var="pageUrl" value="${param.baseUrl}">
                <c:param name="page" value="${pageNumber}"/>
                <c:if test="${not empty param.keyword}"><c:param name="keyword" value="${param.keyword}"/></c:if>
                <c:if test="${not empty param.categoryId}"><c:param name="categoryId" value="${param.categoryId}"/></c:if>
                <c:if test="${not empty param.minPrice}"><c:param name="minPrice" value="${param.minPrice}"/></c:if>
                <c:if test="${not empty param.maxPrice}"><c:param name="maxPrice" value="${param.maxPrice}"/></c:if>
                <c:if test="${not empty param.status}"><c:param name="status" value="${param.status}"/></c:if>
            </c:url>
            <c:choose>
                <c:when test="${pageNumber == param.page}">
                    <span class="current" aria-current="page"><c:out value="${pageNumber}"/></span>
                </c:when>
                <c:otherwise><a href="${pageUrl}"><c:out value="${pageNumber}"/></a></c:otherwise>
            </c:choose>
        </c:forEach>
    </nav>
</c:if>
