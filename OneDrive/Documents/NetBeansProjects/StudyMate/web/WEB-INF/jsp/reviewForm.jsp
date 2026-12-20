<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="mybookings"/><c:set var="crumb" value="Rate session"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">Share your feedback</p>
    <h1>Rate your session</h1>
    <p class="sub">With <c:out value="${booking.tutorName}"/> &middot; <c:out value="${booking.subjectName}"/> &middot; ${booking.date}</p>
</div>
<div class="card" style="max-width:520px">
    <form method="post" action="${ctx}/review">
        <input type="hidden" name="bookingId" value="${booking.bookingId}">
        <label>Rating
            <select name="rating" required>
                <option value="5">5 - Excellent</option><option value="4">4 - Good</option><option value="3">3 - Okay</option>
                <option value="2">2 - Poor</option><option value="1">1 - Very poor</option>
            </select>
        </label>
        <label>Comment (optional) <textarea name="text" rows="4" maxlength="500"></textarea></label>
        <button class="btn" type="submit">Submit review</button>
    </form>
</div>
<%@ include file="footer.jspf" %>
