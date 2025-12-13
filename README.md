# 🐾 Pet Food Review Analysis System

## 🌟 Project Overview

This is my final project for certificate `Generative AI for Java and Spring Development`.

This system is a two-stage data processing pipeline designed to extract sentiment, categorize, and provide actionable suggestions from pet food customer reviews. It combines the speed of traditional NLP with the deep contextual understanding of the Google Gemini API.

## 📐 Architecture

The pipeline processes data sequentially:

1.  **Stage 1: Sentiment Analysis** (using `ReviewSentimentAnalyzerService` with Stanford CoreNLP)
2.  **Stage 2: Categorization & Insights** (using `ReviewGeminiAnalyzerService` with Google Gemini)

### Data Flow

`petfood_review.txt` ➡️ **Stage 1** ➡️ `petfood_review_output.txt` ➡️ **Stage 2** ➡️ `localhost:8080`

![PetFoodCustomerReviewDashboard.jpeg](PetFoodCustomerReviewDashboard.jpeg)

---

## 🛠 Getting Started

### Prerequisites

Before running the services, ensure you have the following installed and configured:

1.  **Java Development Kit (JDK) 17+**
2.  **Apache Maven 3.6+**
3.  **Google Gemini API Key:** You must set your API key as an environment variable for the second service:
    ```bash
    export gemini_api_key="YOUR_API_KEY_HERE"
    ```

---

## 1️⃣ ReviewSentimentAnalyzerService (Stage 1)

### Description

This is the initial analysis service. It consumes the raw review data from `petfood_review.txt`, uses the Stanford CoreNLP library to perform sentiment analysis, and writes the annotated reviews to the intermediate file, `petfood_review_output.txt`.

### Execution

1.  **Build (if necessary):** Navigate to the service directory and build the JAR.
    ```bash
    cd ReviewSentimentAnalyzerService
    mvn clean package
    ```
2.  **Run:** Execute the packaged JAR file.
    ```declarative
    java -jar ReviewSentimentAnalyzerService-1.0-SNAPSHOT.jar
    ```

### Input/Output

| Component | File Name | Content                                                                 |
| :--- | :--- |:------------------------------------------------------------------------|
| **Input** | `petfood_review.txt` | Structured customer reviews.                                            |
| **Output** | `petfood_review_output.txt` | Reviews annotated with sentiment (e.g., *Positive, Negative, Neutral*). |

---

## 2️⃣ ReviewGeminiAnalyzerService (Stage 2)

### Description

This service performs the deep, contextual analysis. It reads the sentiment-annotated data from `petfood_review_output.txt` and uses the Google Gemini API to categorize the review and generate improvement suggestions.

### Categorization

Each review is categorized into one or more of the following aspects:
* **Quality**
* **Taste**
* **Price**
* **Uncategorized**

### Execution

1.  **Navigate:** Change directory to the Spring Boot service.
    ```bash
    cd ReviewGeminiAnalyzerService
    ```
2.  **Run:** Start the application using the Spring Boot plugin.
    ```declarative
    mvn spring-boot:run
    ```

### Input/Output

| Component | File Name                   | Content                                                                                |
| :--- |:----------------------------|:---------------------------------------------------------------------------------------|
| **Input** | `petfood_review_output.txt` | Output from Stage 1.                                                                   |
| **Output** | `localhost:8080`   | Web page including original review, sentiment, categories, and suggested improvements. |

---