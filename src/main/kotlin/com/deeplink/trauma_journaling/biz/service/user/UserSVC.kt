package com.deeplink.trauma_journaling.biz.service.user

import com.deeplink.trauma_journaling.biz.controller.login.SignUpRequest
import com.deeplink.trauma_journaling.biz.dao.user.UserDAO
import com.deeplink.trauma_journaling.biz.domain.user.AuthProvider
import com.deeplink.trauma_journaling.biz.domain.user.UserVO
import com.deeplink.trauma_journaling.exception.AppException
import jakarta.validation.Valid
import org.springframework.security.crypto.password.PasswordEncoder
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
    fun register(@Valid req : SignUpRequest): Int {
        if (req.password != req.passwordConfirm)        throw AppException("비밀번호가 일치하지 않습니다.")
        if (hasUser(req.email))                         throw AppException("이미 사용중인 이메일입니다.")
        if (!isValidPwLetterAllowed(req.password))      throw AppException("영어 대소문자, 숫자, 특수기호만 허용됩니다.")

        val encodedPw = passwordEncoder.encode(req.password)      // 비밀번호 해싱
        return insert(UserVO(email = req.email, pw = encodedPw, provider = AuthProvider.LOCAL.toString().lowercase()))
    }

    private fun isValidPwLetterAllowed(password: String): Boolean {
        val pattern = Regex("[^A-Za-z0-9!@#\\\$%\\^&\\*\\(\\)\\-_=\\+\\[\\]\\{\\}\\\\|;:'\",\\.<>/\\?`~]")
        if (pattern.containsMatchIn(password)) return false;
        return true;
    }

    @Transactional
    fun insert(user: UserVO) = userDAO.insert(user)

    @Transactional
    fun updateLastLogin(email: String?) = userDAO.updateLastLogin(email)
}