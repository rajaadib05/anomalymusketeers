<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="active" value="mybookings"/><c:set var="crumb" value="Payment"/>
<%@ include file="header.jspf" %>
<div class="page-head">
    <p class="eyebrow">Secure checkout</p>
    <h1>Pay for your session</h1>
    <p class="sub">Review the bill, pick a payment method and confirm.</p>
</div>
<div class="grid-2">
    <div class="card">
        <h4>Session summary</h4>
        <table class="bill">
            <tr><td>Tutor</td><td><c:out value="${booking.tutorName}"/></td></tr>
            <tr><td>Subject</td><td><c:out value="${booking.subjectName}"/></td></tr>
            <tr><td>Date</td><td>${booking.date}</td></tr>
            <tr><td>Time</td><td>${booking.startTime} - ${booking.endTime}</td></tr>
            <tr><td>Duration</td><td><fmt:formatNumber value="${booking.durationMin / 60}" maxFractionDigits="2"/> hour(s)</td></tr>
            <tr><td>Hourly rate</td><td>RM <fmt:formatNumber value="${booking.rate}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
            <tr class="total"><td>Total to pay</td><td>RM <fmt:formatNumber value="${booking.amount}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
        </table>
    </div>
    <div class="card">
        <h4>Payment method</h4>
        <form method="post" action="${ctx}/payment" id="payForm">
            <input type="hidden" name="sessionId" value="${booking.bookingId}">
            <label>Method
                <select name="method" id="payMethod">
                    <c:forEach var="m" items="${methods}"><option value="<c:out value='${m}'/>"><c:out value="${m}"/></option></c:forEach>
                </select>
            </label>
            <div id="cardFields">
                <label>Card number <input type="text" name="cardNumber" inputmode="numeric" maxlength="23" placeholder="1234 5678 9012 3456" autocomplete="off"></label>
                <div class="form-row">
                    <label>Expiry (MM/YY) <input type="text" name="expiry" maxlength="5" placeholder="08/29" autocomplete="off"></label>
                    <label>CVV <input type="password" name="cvv" maxlength="4" placeholder="123" autocomplete="off"></label>
                </div>
            </div>
            <button class="btn" type="submit">Pay RM <fmt:formatNumber value="${booking.amount}" minFractionDigits="2" maxFractionDigits="2"/></button>
            <a class="btn ghost" href="${ctx}/myBookings">Cancel</a>
            <p class="hint">Demo payment: nothing is charged and card details are never stored.</p>
        </form>
    </div>
</div>
<%@ include file="footer.jspf" %>
