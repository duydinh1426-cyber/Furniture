<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Nội Thất An Nhiên</title>
    <style>
        :root{font-family:Arial,sans-serif;color:#24312b;background:#f7f8f6;line-height:1.55}
        *{box-sizing:border-box}body{margin:0}a{color:#246448;text-decoration:none}
        a:hover{text-decoration:underline}.site-header{background:#fff;border-bottom:1px solid #e1e8e3}
        .container{width:min(1120px,92%);margin:0 auto}.topbar{min-height:68px;display:flex;align-items:center;justify-content:space-between;gap:20px}
        .brand{font-size:1.3rem;font-weight:700;color:#1f513b}.nav-links{display:flex;align-items:center;gap:16px;flex-wrap:wrap}
        .logout-form{margin:0}.logout-button{background:transparent;color:#246448;padding:0;border-radius:0}
        .logout-button:hover{background:transparent;color:#1e5138;text-decoration:underline}
        .categories-nav{display:flex;gap:18px;overflow:auto;padding:10px 0;color:#51645a}
        main.container{min-height:65vh;padding-top:28px;padding-bottom:48px}
        h1,h2,h3{line-height:1.2;color:#1d382b}h1{margin-top:0}p{margin-top:.4rem}
        .btn,button{display:inline-block;border:0;border-radius:7px;background:#276749;color:#fff;padding:10px 16px;font:inherit;cursor:pointer}
        .btn:hover,button:hover{background:#1e5138;color:#fff;text-decoration:none}.btn.secondary{background:#e8eee9;color:#244b37}
        .btn.danger,button.danger{background:#a33d38}.btn.small,button.small{padding:6px 10px;font-size:.9rem}
        .card{background:#fff;border:1px solid #e1e8e3;border-radius:12px;padding:18px;box-shadow:0 2px 8px #183d2810}
        .grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:18px}
        .product-card img,.product-hero-image{width:100%;height:190px;object-fit:cover;background:#edf1ed;border-radius:8px}
        .product-card h3{margin:.65rem 0}.price{font-weight:700;color:#23613f}.muted{color:#68776e}
        .form-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:14px}
        .field{margin-bottom:14px}.field label{display:block;font-weight:600;margin-bottom:5px}
        input,select,textarea{width:100%;border:1px solid #cbd6ce;border-radius:7px;padding:10px;font:inherit;background:#fff;color:inherit}
        textarea{min-height:100px;resize:vertical}.field-error{display:block;color:#a33d38;font-size:.9rem}
        .alert{padding:12px 15px;border-radius:8px;margin:12px 0;background:#fff3dd;color:#704d14}
        .alert.error{background:#fff0ef;color:#8b2f2a}.alert.success{background:#eaf6ed;color:#225c37}
        .table-wrap{overflow-x:auto;background:#fff;border:1px solid #e1e8e3;border-radius:10px}
        table{width:100%;border-collapse:collapse;min-width:680px}th,td{text-align:left;padding:12px;border-bottom:1px solid #e9eeea;vertical-align:middle}
        th{background:#f0f4f1;color:#385344}tr:last-child td{border-bottom:0}
        .actions{display:flex;gap:8px;align-items:center;flex-wrap:wrap}.inline-form{display:inline-flex;gap:8px;align-items:center}
        .inline-form select{width:auto;min-width:130px}.badge{display:inline-block;border-radius:999px;padding:3px 9px;background:#e8eee9;font-size:.86rem}
        .badge.active{background:#e5f4e8;color:#23613f}.badge.inactive,.badge.cancelled,.badge.locked{background:#fbe9e7;color:#8b2f2a}
        .pagination{display:flex;gap:7px;align-items:center;flex-wrap:wrap;margin:22px 0}
        .pagination a,.pagination span{padding:7px 11px;background:#fff;border:1px solid #d6e0d8;border-radius:6px}
        .pagination .current{background:#276749;color:#fff;border-color:#276749}
        .hero{padding:42px;border-radius:16px;background:linear-gradient(120deg,#e9f2eb,#f7efe2);margin-bottom:32px}
        .hero h1{font-size:clamp(2rem,4vw,3rem);max-width:680px}.admin-layout{display:grid;grid-template-columns:210px minmax(0,1fr);gap:22px}
        .admin-sidebar{background:#fff;border:1px solid #e1e8e3;border-radius:10px;padding:14px;height:max-content}
        .admin-sidebar a{display:block;padding:9px;border-radius:6px}.admin-sidebar a:hover{background:#edf4ef;text-decoration:none}
        .admin-content{min-width:0}.site-footer{background:#203d30;color:#eaf2ec;padding:24px 0}
        .empty-state{text-align:center;padding:32px;color:#68776e}
        @media(max-width:700px){.topbar{align-items:flex-start;padding:14px 0;flex-direction:column}.admin-layout{grid-template-columns:1fr}.admin-sidebar{display:flex;gap:6px;overflow:auto}.admin-sidebar a{white-space:nowrap}.hero{padding:25px}}
    </style>
</head>
<body>
<header class="site-header">
    <div class="container topbar">
        <a class="brand" href="<c:url value='/home'/>">Nội Thất An Nhiên</a>
        <nav class="nav-links" aria-label="Điều hướng chính">
            <a href="<c:url value='/products'/>">Sản phẩm</a>
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <a href="<c:url value='/cart'/>">Giỏ hàng (<c:out value="${sessionScope.cartCount}" default="0"/>)</a>
                    <a href="<c:url value='/orders'/>">Đơn hàng</a>
                    <a href="<c:url value='/profile'/>"><c:out value="${sessionScope.currentUser.fullName}"/></a>
                    <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}">
                        <a href="<c:url value='/admin/dashboard'/>">Quản trị</a>
                    </c:if>
                    <form class="logout-form" method="post" action="<c:url value='/logout'/>">
                        <button class="logout-button" type="submit">Đăng xuất</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="<c:url value='/login'/>">Đăng nhập</a>
                    <a href="<c:url value='/register'/>">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
    <div class="container categories-nav" aria-label="Danh mục">
        <a href="<c:url value='/products'/>">Tất cả</a>
        <c:forEach items="${requestScope.categories}" var="category">
            <c:url var="categoryUrl" value="/products">
                <c:param name="categoryId" value="${category.categoryId}"/>
            </c:url>
            <a href="${categoryUrl}"><c:out value="${category.categoryName}"/></a>
        </c:forEach>
    </div>
</header>
<main class="container">
    <c:if test="${not empty requestScope.flashMessage}">
        <div class="alert success" role="status"><c:out value="${requestScope.flashMessage}"/></div>
    </c:if>
