import axios from 'axios';

const keycloakBaseUrl = import.meta.env.VITE_KEYCLOAK_BASE_URL || 'http://localhost:8180';
const realm = import.meta.env.VITE_KEYCLOAK_REALM || 'WebsiteBanDongHoThoiTrang';
const clientId = import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'watch-store-frontend';
const redirectUri = import.meta.env.VITE_KEYCLOAK_REDIRECT_URI || `${window.location.origin}/callback`;
const openIdBaseUrl = `${keycloakBaseUrl}/realms/${realm}/protocol/openid-connect`;

const IdentityProviderService = {
  getGoogleAuthorizationUrl: () => {
    const params = new URLSearchParams({
      client_id: clientId,
      redirect_uri: redirectUri,
      response_type: 'code',
      scope: 'openid',
      kc_idp_hint: 'google',
    });
    return `${openIdBaseUrl}/auth?${params.toString()}`;
  },

  exchangeAuthorizationCode: async (code) => {
    const params = new URLSearchParams({
      grant_type: 'authorization_code',
      client_id: clientId,
      code,
      redirect_uri: redirectUri,
    });
    const response = await axios.post(`${openIdBaseUrl}/token`, params, {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    });
    return response.data;
  },
};

export default IdentityProviderService;
