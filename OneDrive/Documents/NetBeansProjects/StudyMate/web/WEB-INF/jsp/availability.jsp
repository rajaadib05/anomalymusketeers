<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="availability"/><c:set var="crumb" value="Availability"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">For peer mentors</p>
    <h1>Availability</h1>
    <p class="sub">Share your study blocks so students can book you.</p>
</div>
<div class="grid-2">
    <div class="card">
        <h4>Post availability</h4>
        <form method="post" action="${ctx}/tutor/availability" class="time-check">
            <label>Date <input type="date" name="date" required></label>
            <div class="form-row">
                <label>Starts <input type="time" name="start" required></label>
                <label>Ends <input type="time" name="end" required></label>
            </div>
            <button class="btn" type="submit">Post availability</button>
        </form>
    </div>
    <div class="card">
        <h4>My upcoming slots</h4>
        <c:if test="${empty slots}"><p class="empty">No slots posted yet.</p></c:if>
        <ul class="plain">
            <c:forEach var="s" items="${slots}">
                <li style="display:flex;justify-content:space-between;align-items:center;gap:8px">
                    <span>${s.date} &nbsp; ${s.startTime} - ${s.endTime}</span>
                    <form method="post" action="${ctx}/tutor/availability" data-confirm="Remove this slot?">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="availId" value="${s.availId}">
                        <button class="btn small danger" type="submit">Remove</button>
                    </form>
                </li>
            </c:forEach>
        </ul>
    </div>
</div>
<%@ include file="footer.jspf" %>
