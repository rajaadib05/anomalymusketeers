<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="dashboard"/><c:set var="crumb" value="Dashboard"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">Your learning community</p>
    <h1>Overview</h1>
    <p class="sub">A clearer picture of the progress we make together.</p>
</div>
<%@ include file="overview.jspf" %>
<c:if test="${role == 'TUTOR' || role == 'STUDENT'}">
    <%@ include file="calendar.jspf" %>
</c:if>
<%@ include file="footer.jspf" %>
