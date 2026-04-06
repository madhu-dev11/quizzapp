package com.sam.quizapp.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.sam.quizapp.dao.Questiondao;
import com.sam.quizapp.dao.QuizDao;
import com.sam.quizapp.model.Question;
import com.sam.quizapp.model.QuestionWrapper;
import com.sam.quizapp.model.Quiz;
import com.sam.quizapp.model.Response;

@Service
public class QuizService {

	@Autowired
	QuizDao quizdao;
	
	@Autowired
	Questiondao questiondao;

	public ResponseEntity<String> createQuiz(String category, int numQ, String title) {

		List<Question> questions = questiondao.findRandomQuestionByIdCategory(category,numQ,title);
		Quiz quiz = new Quiz();
		
		quiz.setTitle(title);
		quiz.setQuestions(questions);
		quizdao.save(quiz);
		return new ResponseEntity<>("Success",HttpStatus.CREATED);
	}

	public ResponseEntity<List<QuestionWrapper>> getQueryQuestion(int id) {
		
		Optional<Quiz> quiz = quizdao.findById(id);
		List<Question> questionsFromDB= quiz.get().getQuestions();
		List<QuestionWrapper> questionForUser =new ArrayList<>();
		
		for(Question question : questionsFromDB) {
			QuestionWrapper questionWrapper = new QuestionWrapper(question.getId(), question.getQuestionTitle(), question.getOption1(), question.getOption2(), question.getOption3(), question.getOption4());
			questionForUser.add(questionWrapper);
		}
		
		return new ResponseEntity<>(questionForUser,HttpStatus.OK);
	}

	public ResponseEntity<Integer> calculateResult(Integer id, List<Response> response) {
		Quiz quiz = quizdao.findById(id).get();
		List<Question> questions = quiz.getQuestions();
		int right = 0;
		int i = 0;
		for(Response response2 : response) {
			if(response2.getResponse().equals(questions.get(i).getRightAnswer()))
				right++;
			i++;
		}
		return new ResponseEntity<>(right,HttpStatus.OK);
	}
}
