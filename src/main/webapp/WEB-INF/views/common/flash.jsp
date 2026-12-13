<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty successMessage}">
  <div class="alert alert-success" role="status">
    <c:out value="${successMessage}" />
  </div>
</c:if>
<c:if test="${not empty errorMessage}">
  <div class="alert alert-error" role="alert">
    <c:out value="${errorMessage}" />
  </div>
</c:if>
