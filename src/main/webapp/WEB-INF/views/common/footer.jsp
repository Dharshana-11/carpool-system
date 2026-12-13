<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<footer class="site-footer">
    <div class="container footer-inner">
        <div>
            <a class="brand" href="<c:url value='/'/>">Ride<span>Share</span></a>
            <p>Share your ride. Share your journey.</p>
        </div>
        <nav class="footer-links" aria-label="Footer navigation">
            <a href="<c:url value='/'/>">Home</a>
            <a href="<c:url value='/rides/search'/>">Find Rides</a>
        </nav>
    </div>
</footer>
<script src="<c:url value='/assets/js/main.js'/>"></script>
</body>
</html>