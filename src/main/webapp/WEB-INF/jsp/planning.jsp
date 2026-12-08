<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${parametre.titre}" /> - <c:out value="${nomMois} ${annee}" /></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body>

<div class="container py-4">
    <header class="d-flex align-items-center gap-3 mb-4">
        <img class="logo" src="${ctx}${parametre.logo}" alt="Logo" class="logo">
        <h1 class="h2 mb-0"><c:out value="${parametre.titre}" /></h1>
    </header>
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
                        <a href="${ctx}/jour?date=${c.date}"
                        class="calendrier-case case-mois-courant ${c.niveauOccupation}${c.aujourdhui ? ' case-aujourdhui' : ''}">
                            <span class="numero-jour">${c.jour}</span>
                            <span class="contenu-case">
                                <c:choose>
                                    <c:when test="${c.ouvert}">
                                        <span class="d-block">${c.creneauxLibres} libre(s)</span>
                                        <small class="d-block">${c.nbPersonnes} pers.</small>
                                    </c:when>
                                    <c:otherwise>Fermé</c:otherwise>
                                </c:choose>
                            </span>
                        </a>
                     </c:otherwise>
            </c:choose>
        </c:forEach>
    </div>
</div>
</body>
</html>
