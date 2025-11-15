package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.dao.user.UserDAO
import com.deeplink.trauma_journaling.biz.domain.user.AuthProvider
import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.dto.request.terms.TermsRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.ChangeNotiEmailRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.LocalSignupRequest
import com.deeplink.trauma_journaling.biz.dto.response.BaseResponse
import com.deeplink.trauma_journaling.biz.dto.response.terms.TermsResponse
import com.deeplink.trauma_journaling.biz.dto.response.user.LoginResponse
import com.deeplink.trauma_journaling.biz.service.joinqa.JoinQASVC
import com.deeplink.trauma_journaling.exception.AppException
import jakarta.servlet.http.HttpSession
import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Validated
class UserSVC(
        private val userDAO: UserDAO,
        private val passwordEncoder: PasswordEncoder,
        private val joinQASVC: JoinQASVC,
        @Value("\${front.url.success}") private val successRedirectUrl: String,
        @Value("\${front.url.fail}") private val failRedirectUrl: String,
        @Value("\${front.url.terms}") private val termsRedirectUrl: String,
        @Value("\${front.url.join}") private val joinRedirectUrl: String,
) {
    @Transactional(readOnly = true)
    fun isDuplicateEmail(email:String?): Boolean {
        return userDAO.findByEmail(email) != null
    }

    @Transactional
    fun signUpByLocal(@Valid req : LocalSignupRequest, session: HttpSession): BaseResponse<LoginResponse> {
        if (req.password != req.passwordConfirm) throw AppException("비밀번호가 일치하지 않습니다.")
        if (isDuplicateEmail(req.email))         throw AppException("이미 사용중인 이메일입니다.")
        if (!isValidPasswordRule(req.password))  throw AppException("비밀번호는 영문,숫자,특수기호를 모두 포함해야 합니다.")
        if (hasInvalidPassword(req.password))    throw AppException("비밀번호에 허용되지 않는 문자가 포함되어 있습니다.")

        val encodedPassword = passwordEncoder.encode(req.password)      // 비밀번호 해싱
        val newUser = UserVO(email = req.email, password = encodedPassword, provider = AuthProvider.LOCAL.toString().lowercase())
        insert(newUser)
        session.setAttribute("USER_SEQ", newUser.seq)

        val result = LoginResponse(true, true)
        return BaseResponse(true, null, result)
    }

    @Transactional
    fun loginByLocal(email: String, password: String, session: HttpSession): BaseResponse<LoginResponse> {
        val user = userDAO.findLocalByEmail(email) ?:          throw AppException("등록되지 않은 이메일입니다.")
        if (!passwordEncoder.matches(password, user.password)) throw AppException("비밀번호를 확인해주세요.")

        val hasAnswerAllJoinQuestion = joinQASVC.hasAnswerAllJoinQuestion(user.seq) // 정보입력 작성여부
        val hasAnswerAllTerms        = userDAO.hasAnswerAllTerms(user.seq)          // 약관동의 작성여부
        updateLastLogin(user);                      // 최근 로그인 날짜 저장
        session.setAttribute("USER_SEQ", user.seq)  // 세션에 사용자 정보 저장

        val result = LoginResponse(!hasAnswerAllJoinQuestion, !hasAnswerAllTerms)
        return BaseResponse(true, null, result)
    }

    @Transactional
    fun saveTerms(req: List<TermsRequest>, userSeq: Int): BaseResponse<Unit> {
        userDAO.saveTerms(req, userSeq)

        return BaseResponse(true)
    }

    @Transactional(readOnly = true)
    fun getTerms(): BaseResponse<List<TermsResponse>> {
        val result = userDAO.getTerms()

        return BaseResponse(true, null, result)
    }

    @Transactional(rollbackFor = [Exception::class])
    fun signUpBySocial(regId: String, user: OAuth2User): Map<String, Any> {
        val email = when (regId) {
            "google" -> user.getAttribute<String>("email")
            "naver"  -> user.getAttribute<Map<String, Any>>("response")?.get("email") as? String
            "kakao"  -> user.getAttribute<Map<String, Any>>("kakao_account")?.get("email") as? String
            else     -> null
        }
        val providerId = when (regId) {
            "google" -> user.getAttribute<String>("sub")
            "naver"  -> user.getAttribute<Map<String, Any>>("response")?.get("id") as? String
            "kakao"  -> user.getAttribute<Number>("id").toString()
            else     -> null
        }

        val user = userDAO.findBySocialInfo(regId, providerId)
        if (user != null) {
            updateLastLogin(user)
            val hasAnswerAllTerms        = userDAO.hasAnswerAllTerms(user.seq)
            val hasAnswerAllJoinQuestion = joinQASVC.hasAnswerAllJoinQuestion(user.seq)
            val redirectUrl = when {
                !hasAnswerAllTerms -> termsRedirectUrl          // 약관 미동의 있으면 무조건 약관으로
                !hasAnswerAllJoinQuestion -> joinRedirectUrl    // 약관은 다 했고, 정보입력 안한 경우
                else -> successRedirectUrl                      // 둘 다 완료
            }
            return mapOf("userSeq" to user.seq, "redirectUrl" to redirectUrl)
        } else {
            // 같은 이메일로 다른 소셜 또는 로컬로 가입한 경우
            if (isDuplicateEmail(email)) return mapOf("userSeq" to user.seq, "redirectUrl" to failRedirectUrl)
            else {
                val newUser = UserVO(provider = regId, providerId = providerId, email = email)
                insert(newUser)
                return mapOf("userSeq" to user.seq, "redirectUrl" to termsRedirectUrl)
            }
        }
    }


    @Transactional
    fun changeNotiEmail(userSeq: Int, @Valid req: ChangeNotiEmailRequest): BaseResponse<Unit> {
        userDAO.updateNotiEmail(userSeq, req.email)
        return BaseResponse(true, "이메일 변경이 완료되었습니다.")
    }

    @Transactional
    fun insert(user: UserVO) = userDAO.insert(user)

    @Transactional
    fun updateLastLogin(user: UserVO) = userDAO.updateLastLogin(user)

    private fun isValidPasswordRule(password: String): Boolean {
        val hasLetter  = Regex("[A-Za-z]").containsMatchIn(password)
        val hasDigit   = Regex("[0-9]").containsMatchIn(password)
        val hasSpecial = Regex("[!@#\\\$%\\^&\\*\\(\\)\\-_=\\+\\[\\]\\{\\}\\\\|;:'\",\\.<>/\\?`~]")
                        .containsMatchIn(password)

        return hasLetter && hasDigit && hasSpecial
    }

    private fun hasInvalidPassword(password: String): Boolean {
        val hasInvalid = Regex("[^A-Za-z0-9!@#\\\$%\\^&\\*\\(\\)\\-_=\\+\\[\\]\\{\\}\\\\|;:'\",\\.<>/\\?`~]")
                        .containsMatchIn(password)

        return hasInvalid;
    }

}