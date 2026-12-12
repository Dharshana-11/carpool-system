<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="My vehicles"/>
    <jsp:param name="css" value="driver"/>
    <jsp:param name="nav" value="vehicles"/>
</jsp:include>

<main class="site-main page">
    <div class="container">
        <div class="page-header-row">
            <div class="page-header">
                <p class="eyebrow">Driver</p>
                <h1>My vehicles</h1>
            </div>
            <a class="btn btn-primary" href="<c:url value='/driver/vehicles/new'/>">Add vehicle</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>

        <c:choose>
            <c:when test="${empty vehicles}">
                <div class="empty-state">
                    <h2>No vehicles yet</h2>
                    <p>Add a vehicle to start publishing rides.</p>
                    <a class="btn btn-primary" href="<c:url value='/driver/vehicles/new'/>">Add your first vehicle</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="item-grid">
                    <c:forEach var="v" items="${vehicles}">
                        <article class="item-card">
                            <div class="item-top">
                                <h2><c:out value="${v.vehicleModel}"/></h2>
                                <span class="badge"><c:out value="${v.vehicleType}"/></span>
                            </div>
                            <div><span class="plate"><c:out value="${v.vehicleNumber}"/></span></div>
                            <dl class="meta-grid">
                                <div><dt>Seating capacity</dt><dd>${v.seatingCapacity}</dd></div>
                                <div><dt>Type</dt><dd><c:out value="${v.vehicleType}"/></dd></div>
                            </dl>
                            <div class="item-actions">
                                <a class="btn btn-secondary btn-small" href="<c:url value='/driver/vehicles/${v.vehicleId}/edit'/>">Edit</a>
                                <form class="inline-form" method="post"
                                      action="<c:url value='/driver/vehicles/${v.vehicleId}/delete'/>"
                                      data-confirm="Delete this vehicle? This cannot be undone.">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <button type="submit" class="btn btn-danger-outline btn-small">Delete</button>
                                </form>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>