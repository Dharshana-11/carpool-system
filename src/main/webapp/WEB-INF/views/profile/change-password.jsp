<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %> <%@
taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Change password" />
  <jsp:param name="css" value="profile" />
  <jsp:param name="nav" value="profile" />
</jsp:include>

<c:url var="passwordUrl" value="/profile/password" />

<main class="site-main page">
  <div class="container">
    <div class="page-header">
      <p class="eyebrow">Account</p>
      <h1>Change password</h1>
    </div>

    <div class="card form-card">
      <form:form
        method="post"
        action="${passwordUrl}"
        modelAttribute="changePasswordRequest"
        novalidate="novalidate"
      >
        <div class="form-group">
          <form:label path="currentPassword">Current password</form:label>
          <form:password
            path="currentPassword"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="current-password"
          />
          <form:errors
            path="currentPassword"
            cssClass="field-error"
            element="p"
          />
        </div>

        <div class="form-group">
          <form:label path="newPassword">New password</form:label>
          <form:password
            path="newPassword"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="new-password"
          />
          <p class="field-hint">
            At least 8 characters, with a letter and a number
          </p>
          <form:errors path="newPassword" cssClass="field-error" element="p" />
        </div>

        <div class="form-group">
          <form:label path="confirmNewPassword"
            >Confirm new password</form:label
          >
          <form:password
            path="confirmNewPassword"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="new-password"
          />
          <form:errors
            path="confirmNewPassword"
            cssClass="field-error"
            element="p"
          />
        </div>

        <div class="card-actions">
          <button type="submit" class="btn btn-primary">Update password</button>
          <a class="btn btn-outline" href="<c:url value='/profile'/>">Cancel</a>
        </div>
      </form:form>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
