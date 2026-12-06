<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Заказ №${order.id}"/>
<c:set var="nav" value="account"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<h1>Заказ №${order.id}</h1>
<p class="muted">Оформлен <fmt:formatDate value="${order.createdAt}" pattern="dd.MM.yyyy HH:mm"/>. Статус:
    <strong>${order.status == 'NEW' ? 'новый' : order.status}</strong>.</p>

<div class="cartlayout">
    <div class="tablewrap">
        <table class="table">
            <thead><tr><th>Товар</th><th>Размер</th><th>Цена</th><th>Кол-во</th><th class="right">Сумма</th></tr></thead>
            <tbody>
            <c:forEach var="i" items="${order.items}">
                <tr>
                    <td><strong><c:out value="${i.productName}"/></strong><div class="muted"><c:out value="${i.brand}"/></div></td>
                    <td>${i.size == 'ONE' ? 'единый' : i.size}</td>
                    <td><fmt:formatNumber value="${i.price}" minFractionDigits="0" maxFractionDigits="2"/> ₽</td>
                    <td>${i.quantity}</td>
                    <td class="right"><fmt:formatNumber value="${i.lineTotal}" minFractionDigits="0" maxFractionDigits="2"/> ₽</td>
                </tr>
            </c:forEach>
            <tr class="sumrow"><td colspan="4" class="right">Итого</td>
                <td class="right"><strong><fmt:formatNumber value="${order.total}" minFractionDigits="0" maxFractionDigits="2"/> ₽</strong></td></tr>
            </tbody>
        </table>
    </div>

    <aside class="panel summary">
        <h2>Получатель</h2>
        <dl class="facts">
            <dt>ФИО</dt><dd><c:out value="${order.customerName}"/></dd>
            <dt>Телефон</dt><dd><c:out value="${order.phone}"/></dd>
            <dt>E-mail</dt><dd><c:out value="${order.email}"/></dd>
            <dt>Адрес</dt><dd><c:out value="${order.country}"/>, <c:out value="${order.city}"/>, <c:out value="${order.address}"/></dd>
        </dl>
        <a href="${ctx}/catalog" class="btn wide">В каталог</a>
    </aside>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
