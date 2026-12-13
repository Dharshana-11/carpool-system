<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="title" value="Reviews"/>
    <jsp:param name="css" value="bookings"/>
    <jsp:param name="nav" value="reviews"/>
</jsp:include>
<main class="site-main page">
    <div class="container">
        <div class="page-header">
            <h1><c:choose><c:when test="${ownPage}">My reviews</c:when><c:otherwise>Reviews for <c:out value="${userName}"/></c:otherwise></c:choose></h1>
            <p>Average rating: <c:out value="${ratingSummary}"/></p>
        </div>
        <jsp:include page="/WEB-INF/views/common/flash.jsp"/>

        <c:if test="${ownPage}">
            <h2>Waiting for your review</h2>
            <c:if test="${empty pending}"><p>Nothing to review right now.</p></c:if>
            <div class="m3-grid">
                <c:forEach var="o" items="${pending}">
                    <form class="card" method="post" action="<c:url value='/reviews'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <input type="hidden" name="rideId" value="${o.rideId}">
                        <input type="hidden" name="revieweeId" value="${o.revieweeId}">
                        <h2><c:out value="${o.revieweeName}"/></h2>
                        <p><c:out value="${o.route}"/></p>
                        <div class="form-group">
                            <label>Rating
                                <select class="form-control" name="rating" required>
                                    <option value="">Choose</option>
                                    <c:forEach var="i" begin="1" end="5"><option value="${i}">${i}</option></c:forEach>
                                </select>
                            </label>
                        </div>
                        <div class="form-group">
                            <label>Comment (optional)
                                <textarea class="form-control" name="comment" maxlength="500" rows="3"></textarea>
                            </label>
                        </div>
                        <button type="submit" class="btn btn-primary">Submit review</button>
                    </form>
                </c:forEach>
            </div>
        </c:if>

        <h2>Received</h2>
        <c:if test="${empty received}"><p>No reviews yet.</p></c:if>
        <c:forEach var="r" items="${received}">
            <div class="card m3-section">
                <strong>${r.rating}/5 from <c:out value="${r.reviewerName}"/></strong>
                <p><c:out value="${r.comment}"/></p>
                <small><c:out value="${r.route}"/>, <c:out value="${r.date}"/></small>
            </div>
        </c:forEach>

        <c:if test="${ownPage}">
            <h2>Written by you</h2>
            <c:if test="${empty given}"><p>You have not written any reviews.</p></c:if>
            <c:forEach var="r" items="${given}">
                <div class="card m3-section">
                    <strong>${r.rating}/5 to <c:out value="${r.revieweeName}"/></strong>
                    <p><c:out value="${r.comment}"/></p>
                    <small><c:out value="${r.route}"/>, <c:out value="${r.date}"/></small>
                </div>
            </c:forEach>
        </c:if>
    </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp"/>