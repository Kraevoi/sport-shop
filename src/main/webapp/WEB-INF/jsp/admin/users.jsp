<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Пользователи"/>
<c:set var="nav" value="admin"/>
<c:set var="sub" value="users"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>
<%@ include file="/WEB-INF/jsp/fragments/admin-nav.jspf" %>

<div class="pagehead">
    <h1>Пользователи</h1>
    <span class="muted">Всего: ${total}, заблокировано: ${blockedCount}</span>
</div>

<form method="get" action="${ctx}/admin/users" class="searchbar">
    <input type="search" name="q" value="<c:out value='${q}'/>" placeholder="ФИО, e-mail, город, страна или телефон">
    <button type="submit" class="btn">Найти</button>
    <c:if test="${not empty q}"><a href="${ctx}/admin/users" class="btn">Сбросить</a></c:if>
</form>

<div class="tablewrap">
    <table class="table">
        <thead>
        <tr><th>ФИО</th><th>E-mail</th><th>Телефон</th><th>Страна, город</th><th>Роль</th><th>Статус</th><th>Регистрация</th><th></th></tr>
        </thead>
        <tbody>
        <c:forEach var="u" items="${users}">
            <tr>
                <td><a href="${ctx}/admin/users/view?id=${u.id}"><strong><c:out value="${u.fullName}"/></strong></a></td>
                <td><c:out value="${u.email}"/></td>
                <td><c:out value="${u.phone}"/></td>
                <td><c:out value="${u.country}"/>, <c:out value="${u.city}"/></td>
                <td>${u.admin ? 'администратор' : 'покупатель'}</td>
                <td><span class="res ${u.blocked ? 'loss' : 'win'}">${u.blocked ? 'заблокирован' : 'активен'}</span></td>
                <td><fmt:formatDate value="${u.createdAt}" pattern="dd.MM.yyyy"/></td>
                <td class="actions">
                    <a href="${ctx}/admin/users/view?id=${u.id}">Подробнее</a>
                    <c:if test="${u.id != user.id}">
                        <form method="post" action="${ctx}/admin/users/block" class="inline">
                            <input type="hidden" name="id" value="${u.id}">
                            <input type="hidden" name="blocked" value="${u.blocked ? 0 : 1}">
                            <button type="submit" class="linkbtn dark">${u.blocked ? 'Разблокировать' : 'Заблокировать'}</button>
                        </form>
                        <form method="post" action="${ctx}/admin/users/delete" class="inline"
                              onsubmit="return confirm('Удалить пользователя? Действие нельзя отменить.');">
                            <input type="hidden" name="id" value="${u.id}">
                            <button type="submit" class="linkbtn danger">Удалить</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty users}"><tr><td colspan="8" class="muted">Пользователи не найдены.</td></tr></c:if>
        </tbody>
    </table>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
