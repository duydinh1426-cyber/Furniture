<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${not empty param.pageTitle ? param.pageTitle : 'AN NHIEN — Nội Thất Tinh Tế'}"/></title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:ital,wght@0,300;0,400;0,500;0,600;0,700;0,800;1,300&family=Playfair+Display:ital,wght@0,600;0,700;1,600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="<c:url value='/assets/css/base.css'/>?v=20261203u">
    <link rel="stylesheet" href="<c:url value='/assets/css/layout.css'/>?v=20261203u">
    <c:if test="${not empty param.pageCss}">
        <link rel="stylesheet" href="<c:url value='${param.pageCss}'/>?v=20261203u">
    </c:if>
</head>
<body>
<header class="site-header ${param.headerVariant eq 'transparent' ? 'site-header--transparent' : ''}">
    <div class="container topbar">
        <a class="brand" href="<c:url value='/home'/>">AN NHIEN</a>

        <nav class="main-nav" aria-label="Điều hướng chính">
            <a href="<c:url value='/products'/>">Sản phẩm</a>
            <a href="<c:url value='/about'/>">Về Chúng Tôi</a>
            <a href="<c:url value='/contact'/>">Liên Hệ</a>
        </nav>

        <div class="header-tools">
            <form class="header-search" method="get" action="<c:url value='/products'/>" role="search">
                <input type="search"
                       name="keyword"
                       placeholder="Tìm kiếm..."
                       aria-label="Tìm kiếm sản phẩm"
                       value="<c:out value='${param.keyword}'/>">
                <button type="submit" aria-label="Tìm kiếm">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <circle cx="11" cy="11" r="7"/>
                        <path d="m20 20-3.5-3.5"/>
                    </svg>
                </button>
            </form>

            <div class="account-menu">
                <c:choose>
                    <c:when test="${not empty sessionScope.currentUser}">
                        <a class="icon-action" href="<c:url value='/profile'/>" aria-label="Tài khoản">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <circle cx="12" cy="8" r="4"/>
                                <path d="M5 20a7 7 0 0 1 14 0"/>
                            </svg>
                        </a>
                        <div class="account-dropdown">
                            <div class="account-user-head">
                                <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong>
                                <small><c:out value="${sessionScope.currentUser.email}"/></small>
                            </div>
                            <a href="<c:url value='/profile'/>">Hồ sơ cá nhân</a>
                            <a href="<c:url value='/orders'/>">Đơn hàng của tôi</a>
                            <c:if test="${sessionScope.currentUser.role eq 'ADMIN'}">
                                <a href="<c:url value='/admin/dashboard'/>">Trang quản trị</a>
                            </c:if>
                            <form class="logout-form" method="post" action="<c:url value='/logout'/>">
                                <button class="logout-button" type="submit">Đăng xuất</button>
                            </form>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <a class="icon-action" href="<c:url value='/login'/>" aria-label="Đăng nhập tài khoản">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <circle cx="12" cy="8" r="4"/>
                                <path d="M5 20a7 7 0 0 1 14 0"/>
                            </svg>
                        </a>
                        <div class="account-dropdown">
                            <a href="<c:url value='/login'/>">Đăng nhập</a>
                            <a href="<c:url value='/register'/>">Đăng ký tài khoản</a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <a class="icon-action" href="<c:url value='/cart'/>" aria-label="Giỏ hàng">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                    <path d="M6 8h12l1 12H5L6 8Z"/>
                    <path d="M9 8V6a3 3 0 0 1 6 0v2"/>
                </svg>
                <span class="bag-count">(<c:out value="${sessionScope.cartCount}" default="0"/>)</span>
            </a>
        </div>
    </div>
</header>
<main class="container">
    <c:if test="${not empty requestScope.flashMessage}">
        <div class="alert success" role="status"><c:out value="${requestScope.flashMessage}"/></div>
    </c:if>
