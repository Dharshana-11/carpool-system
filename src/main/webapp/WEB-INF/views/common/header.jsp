<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${param.title} | RideShare"/></title>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Oswald:wght@400;500&family=Playfair+Display:wght@600;700&display=swap" rel="stylesheet">

    <link rel="stylesheet" href="<c:url value='/assets/css/style.css'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/forms.css'/>">
    <c:if test="${not empty param.css}">
        <link rel="stylesheet" href="<c:url value='/assets/css/${param.css}.css'/>">
    </c:if>
</head>
<body>
<header class="site-header">
    <div class="container nav">
        <a class="brand" href="<c:url value='/'/>">Ride<span>Share</span></a>

        <button class="nav-toggle" type="button" aria-label="Toggle navigation"
                aria-expanded="false" aria-controls="site-nav">&#9776;</button>

        <nav id="site-nav" class="nav-links" aria-label="Main navigation">
            <a class="nav-link ${param.nav == 'home' ? 'active' : ''}" href="<c:url value='/'/>">Home</a>
            <a class="nav-link ${param.nav == 'rides' ? 'active' : ''}" href="<c:url value='/rides/search'/>">Find Rides</a>
            <sec:authorize access="isAnonymous()">
                <a class="btn btn-ghost-light" href="<c:url value='/login'/>">Login</a>
                <a class="btn btn-primary" href="<c:url value='/register'/>">Register</a>
            </sec:authorize>

            <sec:authorize access="isAuthenticated()">
                <a class="nav-link ${param.nav == 'dashboard' ? 'active' : ''}" href="<c:url value='/driver/dashboard'/>">Dashboard</a>
                <a class="nav-link ${param.nav == 'vehicles' ? 'active' : ''}" href="<c:url value='/driver/vehicles'/>">Vehicles</a>
                <a class="nav-link ${param.nav == 'myrides' ? 'active' : ''}" href="<c:url value='/driver/rides'/>">My Rides</a>
                <a class="nav-link ${param.nav == 'bookings' ? 'active' : ''}" href="<c:url value='/bookings/my-bookings'/>">Bookings</a>
                <a class="nav-link ${param.nav == 'reviews' ? 'active' : ''}" href="<c:url value='/reviews'/>">Reviews</a>
                <a class="nav-link ${param.nav == 'profile' ? 'active' : ''}" href="<c:url value='/profile'/>">Profile</a>
                <form class="logout-form" method="post" action="<c:url value='/logout'/>">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <button class="btn btn-ghost-light" type="submit">Logout</button>
                </form>
            </sec:authorize>
        </nav>
    </div>
</header>