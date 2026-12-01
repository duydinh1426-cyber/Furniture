<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="admin-layout">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>
    <section class="admin-content">
        <h1>Danh mục</h1>
        <c:if test="${not empty error}">
            <div class="alert error" role="alert"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty errors.name}">
            <div class="alert error" role="alert"><c:out value="${errors.name}"/></div>
        </c:if>
        <form class="card actions" method="post" action="<c:url value='/admin/categories/save'/>">
            <input name="name" aria-label="Tên danh mục mới" placeholder="Tên danh mục" required value='<c:out value="${categoryName}"/>' style="max-width:380px">
            <button type="submit">Thêm danh mục</button>
        </form>
        <div class="table-wrap" style="margin-top:18px">
            <table>
                <thead><tr><th>Mã</th><th>Tên danh mục</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                <tbody>
                    <c:forEach items="${categories}" var="category">
                        <tr>
                            <td><c:out value="${category.categoryId}"/></td>
                            <td>
                                <form class="inline-form" method="post" action="<c:url value='/admin/categories/save'/>">
                                    <input type="hidden" name="id" value="${category.categoryId}">
                                    <input name="name" aria-label="Tên danh mục" required value='<c:out value="${category.categoryName}"/>'>
                                    <button class="secondary small" type="submit">Lưu tên</button>
                                </form>
                            </td>
                            <td>
                                <span class="badge ${category.status ? 'active' : 'inactive'}">
                                    <c:out value="${category.status ? 'Đang hiển thị' : 'Đã ẩn'}"/>
                                </span>
                            </td>
                            <td>
                                <form method="post" action="<c:url value='/admin/categories/toggle'/>">
                                    <input type="hidden" name="id" value="${category.categoryId}">
                                    <button class="small ${category.status ? 'danger' : ''}" type="submit">
                                        <c:out value="${category.status ? 'Ẩn' : 'Hiện'}"/>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
