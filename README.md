# Calculadora de Resistores

App Android feito em **Kotlin** com **Jetpack Compose** que calcula o valor de um resistor a partir das cores das faixas.

## O que o app faz

- Escolha entre resistores de **4 ou 5 faixas**
- Toque nas cores de cada faixa e veja o resistor desenhado na tela
- Mostra o valor em Ω, kΩ, MΩ ou GΩ, com a tolerância
- Mostra o valor mínimo e máximo considerando a tolerância

## Tecnologias

- Kotlin
- Jetpack Compose + Material 3
- Testes unitários com JUnit
- Compilação automática com GitHub Actions

## Como baixar o APK

Abra a aba **Actions** deste repositório, entre na última execução com sucesso e baixe o arquivo **calculadora-resistores-apk**.

## Estrutura

- `CorResistor.kt`: as cores, os valores de cada cor e o cálculo
- `MainActivity.kt`: a tela do app
- `CalculadoraResistorTest.kt`: testes do cálculo
