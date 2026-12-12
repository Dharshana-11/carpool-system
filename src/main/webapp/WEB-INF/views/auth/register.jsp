<%@ page contentType="text/html;charset=UTF-8" language="java"
pageEncoding="UTF-8" %> <%@ taglib prefix="c" uri="jakarta.tags.core" %> <%@
taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<jsp:include page="/WEB-INF/views/common/header.jsp">
  <jsp:param name="title" value="Create account" />
  <jsp:param name="css" value="auth" />
  <jsp:param name="nav" value="register" />
</jsp:include>

<c:url var="registerUrl" value="/register" />
<c:url var="loginUrl" value="/login" />

<main class="site-main auth-page">
  <section class="auth-aside">
    <p class="eyebrow">Join the community</p>
    <h2>Travel together, spend less.</h2>
    <p>
      One account lets you offer rides as a driver and book seats as a
      passenger.
    </p>
    <ul class="auth-points">
      <li>Publish rides with your own vehicles</li>
      <li>Find seats on routes you travel</li>
      <li>Split fuel costs fairly</li>
    </ul>
  </section>

  <section class="auth-panel">
    <div class="auth-card">
      <p class="eyebrow">Register</p>
      <h1 class="auth-title">Create your account</h1>

      <%-- form:form binds to the "registerRequest" object and adds the CSRF
      token automatically --%>
      <form:form
        method="post"
        action="${registerUrl}"
        modelAttribute="registerRequest"
        novalidate="novalidate"
      >
        <div class="form-group">
          <form:label path="fullName">Full name</form:label>
          <form:input
            path="fullName"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="name"
            maxlength="100"
          />
          <form:errors path="fullName" cssClass="field-error" element="p" />
        </div>

        <div class="form-group">
          <form:label path="email">Email address</form:label>
          <form:input
            path="email"
            type="email"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="email"
            maxlength="150"
          />
          <form:errors path="email" cssClass="field-error" element="p" />
        </div>

        <div class="form-group">
          <form:label path="phone">Phone number</form:label>
          <form:input
            path="phone"
            type="tel"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="tel"
            maxlength="15"
          />
          <p class="field-hint">10-14 digits, optional leading +</p>
          <form:errors path="phone" cssClass="field-error" element="p" />
        </div>

        <div class="form-group">
          <form:label path="password">Password</form:label>
          <form:password
            path="password"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="new-password"
          />
          <p class="field-hint">
            At least 8 characters, with a letter and a number
          </p>
          <form:errors path="password" cssClass="field-error" element="p" />
        </div>

        <div class="form-group">
          <form:label path="confirmPassword">Confirm password</form:label>
          <form:password
            path="confirmPassword"
            cssClass="form-control"
            cssErrorClass="form-control input-error"
            autocomplete="new-password"
          />
          <form:errors
            path="confirmPassword"
            cssClass="field-error"
            element="p"
          />
        </div>

        <button type="submit" class="btn btn-primary btn-block">
          Create account
        </button>
      </form:form>

      <p class="auth-switch">
        Already have an account? <a href="${loginUrl}">Log in</a>
      </p>
    </div>
  </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
