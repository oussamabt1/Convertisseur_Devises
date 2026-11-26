# CurrencyConverter

Application Android (Kotlin, View Binding) qui convertit un montant entre USD, EUR, TND, GBP, JPY et CAD
à partir de taux fixes, avec l'euro comme devise pivot.

## Fonctionnalités
- Interface en `ConstraintLayout` + clavier numérique personnalisé en `TableLayout` (4 × 3)
- Deux `Spinner` alimentés depuis `res/values/strings.xml` (`devises`)
- Un seul point décimal, montant limité à 10 caractères, touche `C`
- Conversion arrondie à 2 décimales, bouton ⇅ pour inverser les devises
- Toast « Veuillez saisir un montant » si le montant vaut 0
- Orientation verrouillée en portrait

## Formule
`montant en EUR = montant / taux(source)` puis `résultat = montant en EUR × taux(cible)`

## Tests
| Montant | Source | Cible | Résultat |
|---|---|---|---|
| 120 | USD | EUR | 102.56 |
| 100 | EUR | TND | 340.00 |
| 50 | GBP | USD | 67.24 |
| 10 | EUR | EUR | 10.00 |

Captures d'écran dans `screenshots/`.

## Lancer le projet
Ouvrir le dossier dans Android Studio, synchroniser Gradle, lancer sur un émulateur (API 24+).
