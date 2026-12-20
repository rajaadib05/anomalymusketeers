<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="reviews"/><c:set var="crumb" value="Reviews"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">Moderation</p>
    <h1>Reviews</h1>
    <p class="sub">Keep feedback respectful. Remove anything inappropriate.</p>
</div>
<c:if test="${empty reviews}"><div class="card"><p class="empty">No reviews to moderate.</p></div></c:if>
<c:if test="${not empty reviews}">
<table>
    <tr><th>Tutor</th><th>Student</th><th>Subject</th><th>Rating</th><th>Comment</th><th></th></tr>
    <c:forEach var="r" items="${reviews}">
        <tr>
            <td><c:out value="${r.tutorName}"/></td>
            <td><c:out value="${r.studentName}"/></td>
            <td><c:out value="${r.subjectName}"/></td>
            <td><span class="rating">&#9733; ${r.rating}/5</span></td>
            <td><c:out value="${r.text}"/></td>
            <td>
                <form method="post" action="${ctx}/admin/reviews" data-confirm="Delete this review permanently?">
                    <input type="hidden" name="reviewId" value="${r.reviewId}">
                    <button class="btn small danger" type="submit">Delete</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>
</c:if>
<%@ include file="footer.jspf" %>
