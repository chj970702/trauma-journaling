package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.dao.user.UserDAO
import com.deeplink.trauma_journaling.biz.domain.user.AuthProvider
import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.dto.request.user.ChangeEmailRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.LocalLoginRequest
import com.deeplink.trauma_journaling.biz.dto.request.user.LocalSignupRequest
import com.deeplink.trauma_journaling.exception.AppException
import jakarta.validation.Valid
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.validation.annotation.Validated

@Service
@Validated
class UserSVC(
        private val userDAO: UserDAO,
        private val passwordEncoder: PasswordEncoder
) {
    @Transactional(readOnly = true)
    fun isDuplicateEmail(email:String?): Boolean {
        return userDAO.findByEmail(email) != null
    }

    @Transactional
    fun signUpByLocal(@Valid req : LocalSignupRequest): Int {
        if (req.password != req.passwordConfirm) throw AppException("비밀번호가 일치하지 않습니다.")
        if (isDuplicateEmail(req.email))         throw AppException("이미 사용중인 이메일입니다.")
        if (!isValidPasswordRule(req.password))  throw AppException("비밀번호는 영문,숫자,특수기호를 모두 포함해야 합니다.")
        if (hasInvalidPassword(req.password))    throw AppException("비밀번호에 허용되지 않는 문자가 포함되어 있습니다.")

        val encodedPassword = passwordEncoder.encode(req.password)      // 비밀번호 해싱
        return insert(UserVO(email = req.email, password = encodedPassword, provider = AuthProvider.LOCAL.toString().lowercase()))
    }

    @Transactional
    fun loginByLocal(req : LocalLoginRequest) {
        val user = userDAO.findLocalByEmail(req.email) ?:          throw AppException("등록되지 않은 이메일입니다.")
        if (!passwordEncoder.matches(req.password, user.password)) throw AppException("비밀번호를 확인해주세요.")

        updateLastLogin(user);
        // TODO: 세션에 사용자 정보 세팅
    }

    @Transactional(rollbackFor = [Exception::class])
    fun signUpBySocial(regId: String, user: OAuth2User): Int {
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
        var result = 0
        if (user != null) {
            result = updateLastLogin(user)
        } else {
            if (isDuplicateEmail(email)) return result;  // 같은 이메일로 다른 소셜 또는 로컬로 가입한 경우
            else {
                val newUser = UserVO(provider = regId, providerId = providerId, email = email)
                result = insert(newUser)
            }
        }
        return result
    }


    @Transactional
    fun changeEmail(@Valid req: ChangeEmailRequest): Int {
        // TODO: 세션에서 사용자 찾아서, 그 사용자의 이메일 바꿔줌 (seq로)
        val seq = 1
        return userDAO.updateEmail(seq, req.email)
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