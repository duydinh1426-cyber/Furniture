<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>
<div class="admin-layout">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>
    <section class="admin-content">
        <h1>${product.productId > 0 ? 'Cập nhật sản phẩm' : 'Thêm sản phẩm'}</h1>
        <c:if test="${not empty error}">
            <div class="alert error" role="alert"><c:out value="${error}"/></div>
        </c:if>
        <form class="card" method="post" enctype="multipart/form-data" action="<c:url value='/admin/products/save'/>">
            <input type="hidden" name="id" value="${product.productId}">
            <div class="form-grid">
                <div class="field">
                    <label for="productName">Tên sản phẩm</label>
                    <input id="productName" name="productName" required value='<c:out value="${product.productName}"/>'>
                    <c:if test="${not empty errors.productName}"><small class="field-error"><c:out value="${errors.productName}"/></small></c:if>
                </div>
                <div class="field">
                    <label for="categoryId">Danh mục</label>
                    <select id="categoryId" name="categoryId" required>
                        <option value="">Chọn danh mục</option>
                        <c:forEach items="${categories}" var="category">
                            <option value="${category.categoryId}" ${product.categoryId == category.categoryId ? 'selected' : ''}>
                                <c:out value="${category.categoryName}"/>
                            </option>
                        </c:forEach>
                    </select>
                    <c:if test="${not empty errors.categoryId}"><small class="field-error"><c:out value="${errors.categoryId}"/></small></c:if>
                </div>
                <div class="field">
                    <label for="price">Giá (₫)</label>
                    <input id="price" name="price" type="number" min="0" step="1000" required value='<c:out value="${product.price}"/>'>
                    <c:if test="${not empty errors.price}"><small class="field-error"><c:out value="${errors.price}"/></small></c:if>
                </div>
                <div class="field">
                    <label for="stockQuantity">Số lượng tồn kho</label>
                    <input id="stockQuantity" name="stockQuantity" type="number" min="0" required value="${product.stockQuantity}">
                    <c:if test="${not empty errors.stockQuantity}"><small class="field-error"><c:out value="${errors.stockQuantity}"/></small></c:if>
                </div>
                <div class="field">
                    <label for="status">Trạng thái</label>
                    <select id="status" name="status">
                        <option value="ACTIVE" ${product.status eq 'ACTIVE' ? 'selected' : ''}>Đang bán</option>
                        <option value="INACTIVE" ${product.status eq 'INACTIVE' ? 'selected' : ''}>Đã ẩn</option>
                    </select>
                </div>
                <div class="field">
                    <label for="image">Ảnh sản phẩm (JPEG, PNG hoặc GIF, tối đa 5 MB)</label>
                    <input id="image" name="image" type="file" accept="image/jpeg,image/png,image/gif">
                    <c:if test="${not empty errors.imageUrl}"><small class="field-error"><c:out value="${errors.imageUrl}"/></small></c:if>
                    <c:if test="${not empty product.imageUrl}">
                        <c:url var="currentImageUrl" value="${product.imageUrl}"/>
                        <img src="${currentImageUrl}" alt="Ảnh hiện tại của sản phẩm" style="display:block;width:180px;height:130px;object-fit:cover;margin-top:10px;border-radius:8px">
                    </c:if>
                </div>
            </div>
            <div class="field">
                <label for="description">Mô tả</label>
                <textarea id="description" name="description"><c:out value="${product.description}"/></textarea>
                <c:if test="${not empty errors.description}"><small class="field-error"><c:out value="${errors.description}"/></small></c:if>
            </div>
            <div class="actions">
                <button type="submit">Lưu sản phẩm</button>
                <a class="btn secondary" href="<c:url value='/admin/products'/>">Hủy</a>
            </div>
        </form>
    </section>
</div>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
