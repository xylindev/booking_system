<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Planning - <c:out value="${nomMois} ${annee}" /></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body>

<div class="container py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-2">
        <a href="${ctx}/planning?annee=${moisPrecedent.year}&amp;mois=${moisPrecedent.monthValue}"
           class="btn btn-outline-primary">&laquo; Précédent</a>

        <div class="text-center">
            <h1 class="h3 mb-1"><c:out value="${nomMois} ${annee}" /></h1>
            <a href="${ctx}/planning" class="btn btn-sm btn-link text-decoration-none">Revenir à aujourd'hui</a>
        </div>

        <a href="${ctx}/planning?annee=${moisSuivant.year}&amp;mois=${moisSuivant.monthValue}"
           class="btn btn-outline-primary">Suivant &raquo;</a>
    </div>

    <div class="calendrier-grille">
        <c:forEach var="nomJour" items="${joursSemaine}">
            <div class="calendrier-entete">${nomJour}</div>
        </c:forEach>

        <c:forEach var="c" items="${cases}">
            <c:choose>
                <c:when test="${c.vide}">
                    <div class="calendrier-case case-vide"></div>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${ctx}/planning" class="case-form">
                        <input type="hidden" name="date" value="${c.date}">
                        <button type="submit"
                                class="calendrier-case case-mois-courant${c.aujourdhui ? ' case-aujourdhui' : ''}"
                                aria-label="${c.jour} : ${c.clics} clic(s)">
                            <span class="numero-jour">${c.jour}</span>
                            <span class="contenu-case">${c.clics}</span>
                        </button>
                    </form>
                </c:otherwise>
            </c:choose>
        </c:forEach>
    </div>
</div>

</body>
</html>
