<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="m3-tabs" aria-label="Booking pages">
  <a class="btn btn-outline" href="<c:url value='/bookings/my-bookings'/>"
    >My bookings</a
  >
  <a class="btn btn-outline" href="<c:url value='/bookings/requests'/>"
    >Ride requests</a
  >
  <a class="btn btn-outline" href="<c:url value='/payments'/>">Payments</a>
</nav>
