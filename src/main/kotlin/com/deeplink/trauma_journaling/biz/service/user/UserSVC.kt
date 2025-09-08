package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.dao.user.UserDAO
import com.deeplink.trauma_journaling.biz.domain.user.AuthProvider
import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.biz.dto.request.ChangeEmailRequest
import com.deeplink.trauma_journaling.biz.dto.request.SignUpRequest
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
    fun findByEmail(email: String?): UserVO = userDAO.findByEmail(email)

    @Transactional(readOnly = true)
    fun hasUser(email:String?): Boolean{
        if (findByEmail(email) != null) return true;
        return false;
    }
    @Transactional
    fun registerByLocal(@Valid req : SignUpRequest): Int {
        if (req.password != req.passwordConfirm)        throw AppException("비밀번호가 일치하지 않습니다.")
        if (hasUser(req.email))                         throw AppException("이미 사용중인 이메일입니다.")
        if (!isValidPwLetterAllowed(req.password))      throw AppException("영어 대소문자, 숫자, 특수기호만 허용됩니다.")

        val encodedPw = passwordEncoder.encode(req.password)      // 비밀번호 해싱
        return insert(UserVO(email = req.email, pw = encodedPw, provider = AuthProvider.LOCAL.toString().lowercase()))
    }

    @Transactional
    fun changeEmail(@Valid req: ChangeEmailRequest): Int {
        // TODO: 세션에서 사용자 찾아서, 그 사용자의 이메일 바꿔줌 (seq로)
        val seq = 1
        return userDAO.updateEmail(seq, req.email)
    }

    private fun isValidPwLetterAllowed(password: String): Boolean {
        val pattern = Regex("[^A-Za-z0-9!@#\\\$%\\^&\\*\\(\\)\\-_=\\+\\[\\]\\{\\}\\\\|;:'\",\\.<>/\\?`~]")
        if (pattern.containsMatchIn(password)) return false;
        return true;
    }

    @Transactional(rollbackFor = [Exception::class])
    fun registerBySocial(regId: String, user: OAuth2User): Int {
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

        val exist = hasUser(email)
        val result: Int
        if (exist) {
            result = updateLastLogin(email)
        } else {
            val newUser = UserVO(provider = regId, providerId = providerId, email = email)
            result = insert(newUser)
        }
        return result
    }

    @Transactional
    fun insert(user: UserVO) = userDAO.insert(user)

    @Transactional
    fun updateLastLogin(email: String?) = userDAO.updateLastLogin(email)
}