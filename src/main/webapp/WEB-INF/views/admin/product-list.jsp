<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="admin-layout">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>
    <section class="admin-content">
        <div class="actions" style="justify-content:space-between">
            <h1>Sản phẩm</h1>
            <a class="btn" href="<c:url value='/admin/products/new'/>">Thêm sản phẩm</a>
        </div>
        <form class="card actions" method="get" action="<c:url value='/admin/products'/>">
            <label for="keyword">Tìm sản phẩm</label>
            <input id="keyword" name="keyword" value='<c:out value="${keyword}"/>' style="max-width:360px">
            <button type="submit">Tìm</button>
        </form>
        <c:choose>
            <c:when test="${empty result.items}">
                <div class="card empty-state">Không có sản phẩm phù hợp.</div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap" style="margin-top:16px">
                    <table>
                        <thead><tr><th>Mã</th><th>Ảnh</th><th>Sản phẩm</th><th>Danh mục</th><th>Giá</th><th>Tồn kho</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                        <tbody>
                            <c:forEach items="${result.items}" var="product">
                                <tr>
                                    <td><c:out value="${product.productId}"/></td>
                                    <td>
                                        <c:if test="${not empty product.imageUrl}">
                                            <c:url var="productImageUrl" value="${product.imageUrl}"/>
                                            <img src="${productImageUrl}" alt="" style="width:60px;height:48px;object-fit:cover;border-radius:5px">
                                        </c:if>
                                    </td>
                                    <td><c:out value="${product.productName}"/></td>
                                    <td><c:out value="${product.categoryName}"/></td>
                                    <td><fmt:formatNumber value="${product.price}" pattern="#,##0"/> ₫</td>
                                    <td><c:out value="${product.stockQuantity}"/></td>
                                    <td><span class="badge ${product.status eq 'ACTIVE' ? 'active' : 'inactive'}"><c:out value="${product.status}"/></span></td>
                                    <td>
                                        <div class="actions">
                                            <c:url var="editUrl" value="/admin/products/edit"><c:param name="id" value="${product.productId}"/></c:url>
                                            <a class="btn secondary small" href="${editUrl}">Sửa</a>
                                            <c:if test="${product.status eq 'ACTIVE'}">
                                                <form method="post" action="<c:url value='/admin/products/hide'/>">
                                                    <input type="hidden" name="id" value="${product.productId}">
                                                    <button class="danger small" type="submit">Ẩn</button>
                                                </form>
                                            </c:if>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <jsp:include page="/WEB-INF/views/common/pagination.jsp">
                    <jsp:param name="baseUrl" value="/admin/products"/>
                    <jsp:param name="page" value="${result.page}"/>
                    <jsp:param name="totalPages" value="${result.totalPages}"/>
                    <jsp:param name="keyword" value="${keyword}"/>
                </jsp:include>
            </c:otherwise>
        </c:choose>
    </section>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
