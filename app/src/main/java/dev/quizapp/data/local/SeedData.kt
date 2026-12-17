package dev.quizapp.data.local

import dev.quizapp.data.local.entity.CategoryEntity
import dev.quizapp.data.local.entity.QuestionEntity
import dev.quizapp.domain.Difficulty

object SeedData {

    val sampleCategories = listOf("Geography", "Science", "History", "Sports")
        .map { CategoryEntity(name = it) }

    val sampleQuestions = listOf(
        QuestionEntity(
            question = "What is the capital of Germany?",
            optionA = "Berlin", optionB = "Munich", optionC = "Hamburg", optionD = "Frankfurt",
            correctAnswer = "Berlin", category = "Geography", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "Which planet is known as the Red Planet?",
            optionA = "Earth", optionB = "Mars", optionC = "Venus", optionD = "Jupiter",
            correctAnswer = "Mars", category = "Science", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "What is the capital of France?",
            optionA = "London", optionB = "Berlin", optionC = "Paris", optionD = "Madrid",
            correctAnswer = "Paris", category = "Geography", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "How many continents are there on Earth?",
            optionA = "5", optionB = "6", optionC = "7", optionD = "8",
            correctAnswer = "7", category = "Geography", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "What is the chemical symbol for water?",
            optionA = "WA", optionB = "H2O", optionC = "HO2", optionD = "OW",
            correctAnswer = "H2O", category = "Science", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "How many legs does a spider have?",
            optionA = "6", optionB = "8", optionC = "10", optionD = "12",
            correctAnswer = "8", category = "Science", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "In which year did World War II end?",
            optionA = "1943", optionB = "1944", optionC = "1945", optionD = "1946",
            correctAnswer = "1945", category = "History", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "Who painted the Mona Lisa?",
            optionA = "Michelangelo", optionB = "Raphael", optionC = "Leonardo da Vinci", optionD = "Donatello",
            correctAnswer = "Leonardo da Vinci", category = "History", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "How many players are on a football team?",
            optionA = "9", optionB = "10", optionC = "11", optionD = "12",
            correctAnswer = "11", category = "Sports", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "Which country won the FIFA World Cup in 2014?",
            optionA = "Brazil", optionB = "Argentina", optionC = "Germany", optionD = "France",
            correctAnswer = "Germany", category = "Sports", difficulty = Difficulty.MEDIUM
        ),
        QuestionEntity(
            question = "What is the largest ocean on Earth?",
            optionA = "Atlantic", optionB = "Indian", optionC = "Arctic", optionD = "Pacific",
            correctAnswer = "Pacific", category = "Geography", difficulty = Difficulty.MEDIUM
        ),
        QuestionEntity(
            question = "What is the speed of light (approx.)?",
            optionA = "300,000 km/s", optionB = "150,000 km/s", optionC = "450,000 km/s", optionD = "100,000 km/s",
            correctAnswer = "300,000 km/s", category = "Science", difficulty = Difficulty.MEDIUM
        ),
        QuestionEntity(
            question = "Who was the first person to walk on the moon?",
            optionA = "Buzz Aldrin", optionB = "Neil Armstrong", optionC = "Yuri Gagarin", optionD = "John Glenn",
            correctAnswer = "Neil Armstrong", category = "History", difficulty = Difficulty.MEDIUM
        ),
        QuestionEntity(
            question = "What is the capital of Japan?",
            optionA = "Osaka", optionB = "Kyoto", optionC = "Tokyo", optionD = "Hiroshima",
            correctAnswer = "Tokyo", category = "Geography", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "How many bones are in the adult human body?",
            optionA = "186", optionB = "206", optionC = "226", optionD = "246",
            correctAnswer = "206", category = "Science", difficulty = Difficulty.MEDIUM
        ),
        QuestionEntity(
            question = "Which element has the atomic number 1?",
            optionA = "Helium", optionB = "Oxygen", optionC = "Hydrogen", optionD = "Carbon",
            correctAnswer = "Hydrogen", category = "Science", difficulty = Difficulty.MEDIUM
        ),
        QuestionEntity(
            question = "In which city were the 1936 Olympic Games held?",
            optionA = "Paris", optionB = "London", optionC = "Berlin", optionD = "Rome",
            correctAnswer = "Berlin", category = "Sports", difficulty = Difficulty.HARD
        ),
        QuestionEntity(
            question = "What is the longest river in the world?",
            optionA = "Amazon", optionB = "Yangtze", optionC = "Mississippi", optionD = "Nile",
            correctAnswer = "Nile", category = "Geography", difficulty = Difficulty.MEDIUM
        ),
        QuestionEntity(
            question = "Who wrote the play Romeo and Juliet?",
            optionA = "Charles Dickens", optionB = "William Shakespeare", optionC = "Jane Austen", optionD = "Mark Twain",
            correctAnswer = "William Shakespeare", category = "History", difficulty = Difficulty.EASY
        ),
        QuestionEntity(
            question = "What is the hardest natural material?",
            optionA = "Gold", optionB = "Iron", optionC = "Diamond", optionD = "Quartz",
            correctAnswer = "Diamond", category = "Science", difficulty = Difficulty.EASY
        )
    )
}
