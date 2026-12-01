<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="admin-layout">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>
    <section class="admin-content">
        <h1>Người dùng</h1>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Mã</th><th>Họ tên</th><th>Email</th><th>Vai trò</th><th>Trạng thái</th><th>Ngày tạo</th><th>Thao tác</th></tr></thead>
                <tbody>
                    <c:forEach items="${users}" var="user">
                        <tr>
                            <td><c:out value="${user.userId}"/></td>
                            <td><c:out value="${user.fullName}"/></td>
                            <td><c:out value="${user.email}"/></td>
                            <td><c:out value="${user.role}"/></td>
                            <td><span class="badge ${user.status eq 'ACTIVE' ? 'active' : 'locked'}"><c:out value="${user.status}"/></span></td>
                            <td><c:out value="${user.createdAt}"/></td>
                            <td>
                                <form class="inline-form" method="post" action="<c:url value='/admin/users/status'/>">
                                    <input type="hidden" name="userId" value="${user.userId}">
                                    <select name="status" aria-label="Trạng thái tài khoản">
                                        <c:forEach items="${statusList}" var="userStatus">
                                            <option value="${userStatus}" ${user.status eq userStatus ? 'selected' : ''}><c:out value="${userStatus}"/></option>
                                        </c:forEach>
                                    </select>
                                    <button class="small" type="submit">Lưu</button>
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
