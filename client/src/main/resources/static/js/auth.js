(function() {

    const isAuthenticated = !!sessionStorage.getItem('accessToken');
    const rolesString = sessionStorage.getItem('roles'); // "ROLE_MEMBER,ROLE_ADMIN"
    
    const userRoles = rolesString ? rolesString.split(',') : []; //["ROLE_MEMBER", "ROLE_ADMIN"]

    const isAnonymous = !isAuthenticated;

    const hasRole = (role) => {
        return isAuthenticated && userRoles.includes(role);
    };

    const showAdminLinks = hasRole('ROLE_ADMIN');
    const showMemberLinks = hasRole('ROLE_MEMBER') || hasRole('ROLE_ADMIN');

    const setLinkVisibility = (href, shouldShow) => {
        const link = document.querySelector(`header ul li a[href="${href}"]`);
        
        if (link) {
            link.parentElement.style.display = shouldShow ? 'list-item' : 'none';
        }
    };

    // 규칙 적용
    setLinkVisibility('/', true); 
    setLinkVisibility('/login.html', isAnonymous);
    setLinkVisibility('/join.html', isAnonymous);
    setLinkVisibility('/logout.html', isAuthenticated);
    setLinkVisibility('/member.html', showMemberLinks); 
    setLinkVisibility('/admin.html', showAdminLinks); 

})();


const API_BASE_URL = 'http://localhost:8888';

function redirectToLogin() {
    console.error('세션이 만료되었거나 유효하지 않습니다. 로그인 페이지로 이동합니다.');
    
    sessionStorage.removeItem('accessToken');
    sessionStorage.removeItem('username');
    sessionStorage.removeItem('roles'); 
    
    /*if (!window.location.href.endsWith('login.html')) {
        alert('세션이 만료되었습니다. 다시 로그인해주세요.');
        window.location.href = 'login.html'; // 로그인 페이지로 이동
    }*/
}

// Access Token 재발급 요청
async function reissueToken() {
    try {
        const response = await fetch(`${API_BASE_URL}/reissue`, {
            method: 'POST',
            credentials: 'include',
        });

        if (response.ok) {
        
            const newAccessToken = response.headers.get('Authorization');
            if (!newAccessToken) {
                console.error('응답 헤더에 새 Access Token이 없습니다.');
                return false;
            }
            
            sessionStorage.setItem('accessToken', newAccessToken);
            console.log('Access Token이 성공적으로 재발급되었습니다.');
            return true;

        } else {
            console.error('Refresh Token이 만료되었거나 유효하지 않습니다.');
            return false;
        }
    } catch (error) {
        console.error('토큰 재발급 중 네트워크 오류 발생:', error);
        return false;
    }
}

//인증 요청 함수
async function authFetch(url, options = {}) {
    
	
    const accessToken = sessionStorage.getItem('accessToken');
    if (!accessToken) {
        console.error('Access Token이 없습니다. 로그인 상태가 아닙니다.');
        redirectToLogin();
        throw new Error('No Access Token. Redirecting to login.');
    }

    const headers = {
        'Authorization': accessToken,
        ...options.headers,
    };

    const fetchOptions = {
        ...options,
        headers,
        credentials: 'include',
    };

    let response = await fetch(API_BASE_URL + url, fetchOptions);

    if (response.status === 401) {
        console.warn('Access Token이 만료되었습니다. 재발급을 시도합니다...');
        
        const reissueSuccess = await reissueToken();

        if (reissueSuccess) {
            console.log('새 토큰으로 원래 요청을 재시도합니다...');
            fetchOptions.headers['Authorization'] = sessionStorage.getItem('accessToken');
            response = await fetch(API_BASE_URL + url, fetchOptions);

        } else {
            redirectToLogin();
            throw new Error('Token reissue failed, user logged out.');
        }
    }

    if (!response.ok) {
        if (response.status === 403) {
            alert('이 리소스에 접근할 권한이 없습니다.');
            window.location.href = 'index.html'; 
        }
        throw new Error(`Server error: ${response.status} ${response.statusText}`);
    }

    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
        return response.json(); 
    }
    return response.text(); 
}