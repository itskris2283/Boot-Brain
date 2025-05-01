//document.getElementById('quiz-form').addEventListener('submit', function (e) {
//    e.preventDefault();
//    let score = 0;
//    const questions = document.querySelectorAll('.question');
//    let resultHTML = '<h2>Quiz Results</h2>';
//
//    questions.forEach((question, index) => {
//        const selectedAnswer = question.querySelector('input[type="radio"]:checked');
//        const correctAnswer = question.getAttribute('data-correct-answer');
//
//        if (selectedAnswer) {
//            if (selectedAnswer.value === correctAnswer) {
//                score++;
//                resultHTML += `<p>Question ${index + 1}: Correct!</p>`;
//            } else {
//                resultHTML += `<p>Question ${index + 1}: Incorrect. The correct answer was <strong>${correctAnswer}</strong>.</p>`;
//            }
//        } else {
//            resultHTML += `<p>Question ${index + 1}: Not answered. The correct answer was <strong>${correctAnswer}</strong>.</p>`;
//        }
//    });
//
//    resultHTML += `<p>Your score is <strong>${score}</strong> out of ${questions.length}.</p>`;
//    document.getElementById('result').innerHTML = resultHTML;
//});